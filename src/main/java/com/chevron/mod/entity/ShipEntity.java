package com.chevron.mod.entity;

import com.chevron.mod.ChevronConfig;
import com.chevron.mod.gate.GateTravel;
import com.chevron.mod.menu.ShipCargoMenu;
import com.chevron.mod.registry.ModItems;
import com.chevron.mod.registry.ModSounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Flyable Stargate ship. Built from Ship Hull blocks and a Ship Core.
 * Every ship has a forward weapon (default key G), a 27-slot cargo hold
 * (Shift-right-click a ship you are not riding), hull health and multiple seats on large ships.
 *
 * Seat, passenger and flight control structure is adapted from Simple Planes'
 * PlaneEntity (LGPL-3.0, Copyright przemykomo / SappyInsane):
 * https://github.com/przemykomo/simple-planes/blob/master/src/main/java/xyz/przemyk/simpleplanes/entities/PlaneEntity.java
 * That adapted portion remains under LGPL-3.0. See CREDITS.md.
 */
public final class ShipEntity extends Entity {
    private static final EntityDataAccessor<String> KIND =
            SynchedEntityData.defineId(ShipEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Float> HULL =
            SynchedEntityData.defineId(ShipEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> SHIELD =
            SynchedEntityData.defineId(ShipEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> SHIELD_FLASH =
            SynchedEntityData.defineId(ShipEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> CLOAK =
            SynchedEntityData.defineId(ShipEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DORMANT =
            SynchedEntityData.defineId(ShipEntity.class, EntityDataSerializers.BOOLEAN);
    public static final int CARGO_SLOTS = 27;
    public static final int WEAPON_COOLDOWN_TICKS = 8;
    public static final float REPAIR_PER_HULL_BLOCK = 25.0F;

    private final SimpleContainer cargo = new SimpleContainer(CARGO_SLOTS);
    private int fireCooldown;
    private int crashCooldown;
    private int engineSoundCooldown;
    private int shieldRegenCooldown;
    private int aiFireCooldown;
    private int cloakDrainCounter;
    private boolean hostile;

    public ShipEntity(EntityType<? extends ShipEntity> type, Level level) {
        super(type, level);
        this.blocksBuilding = false;
    }

    public ShipKind getKind() {
        return ShipKind.byId(entityData.get(KIND));
    }

    public void setKind(ShipKind kind) {
        entityData.set(KIND, kind.id());
        if (entityData.get(HULL) <= 0.0F) {
            entityData.set(HULL, getMaxHull());
        } else {
            entityData.set(HULL, Math.min(entityData.get(HULL), getMaxHull()));
        }
        if (entityData.get(SHIELD) <= 0.0F) {
            entityData.set(SHIELD, getMaxShield());
        } else {
            entityData.set(SHIELD, Math.min(entityData.get(SHIELD), getMaxShield()));
        }
        refreshDimensions();
    }

    public float getShield() {
        return entityData.get(SHIELD);
    }

    public void setShield(float value) {
        entityData.set(SHIELD, Mth.clamp(value, 0.0F, getMaxShield()));
    }

    /** Ticks left for the shield-hit bubble. Zero hides the bubble. */
    public int getShieldFlash() {
        return entityData.get(SHIELD_FLASH);
    }

    public void setShieldFlash(int ticks) {
        entityData.set(SHIELD_FLASH, Math.max(0, ticks));
    }

    public float getMaxShield() {
        return Math.max(0.0F, ChevronConfig.SHIP_SHIELD_BASE.get() * getKind().hullScale());
    }

    /** True for a dormant ship that only a gene carrier can wake. */
    public boolean isDormant() {
        return entityData.get(DORMANT);
    }

    public void setDormant(boolean dormant) {
        entityData.set(DORMANT, dormant);
    }

    public boolean isHostile() {
        return hostile;
    }

    public void setHostile(boolean hostile) {
        this.hostile = hostile;
    }

    public float getHull() {
        return entityData.get(HULL);
    }

    public float getMaxHull() {
        return Math.max(1.0F, ChevronConfig.SHIP_HULL_HEALTH.get() * getKind().hullScale());
    }

    public void setHull(float value) {
        entityData.set(HULL, Mth.clamp(value, 0.0F, getMaxHull()));
    }

    public boolean isDisabled() {
        return getHull() <= 0.0F;
    }

    public boolean repair(float amount) {
        if (getHull() >= getMaxHull()) {
            return false;
        }
        setHull(getHull() + amount);
        return true;
    }

    public void hurtHull(float amount, ServerLevel level) {
        if (isDisabled() || amount <= 0.0F) {
            return;
        }
        // Any hit, on shield or hull, delays shield recharge.
        shieldRegenCooldown = ChevronConfig.SHIP_SHIELD_REGEN_DELAY.get();
        boolean shieldBroken = false;
        float shield = getShield();
        if (shield > 0.0F) {
            setShieldFlash(40);
            float absorbed = Math.min(shield, amount);
            float remainingShield = shield - absorbed;
            if (remainingShield <= 0.05F) {
                remainingShield = 0.0F;
                shieldBroken = true;
            }
            setShield(remainingShield);
            amount -= absorbed;
            level.sendParticles(ParticleTypes.END_ROD, getX(), getY() + getBbHeight() * 0.5, getZ(),
                    8, getBbWidth() * 0.4, getBbHeight() * 0.3, getBbWidth() * 0.4, 0.03);
            level.playSound(null, getX(), getY(), getZ(), ModSounds.SHIELD_HIT.get(), SoundSource.PLAYERS, 0.8F, 1.2F);
            if (getFirstPassenger() instanceof Player pilot) {
                pilot.displayClientMessage(Component.translatable("message.chevron.ship_shield",
                        String.format("%.0f", getShield()), String.format("%.0f", getMaxShield())), true);
            }
            if (amount <= 0.001F) {
                if (shieldBroken && getFirstPassenger() instanceof Player pilot) {
                    pilot.displayClientMessage(Component.translatable("message.chevron.ship_shield_down"), true);
                }
                return;
            }
        }
        setHull(getHull() - amount);
        level.sendParticles(ParticleTypes.SMOKE, getX(), getY() + getBbHeight() * 0.5, getZ(),
                10, getBbWidth() * 0.4, getBbHeight() * 0.3, getBbWidth() * 0.4, 0.04);
        level.sendParticles(ParticleTypes.CRIT, getX(), getY() + getBbHeight() * 0.5, getZ(),
                8, getBbWidth() * 0.3, getBbHeight() * 0.2, getBbWidth() * 0.3, 0.03);
        level.playSound(null, getX(), getY(), getZ(), ModSounds.SHIELD_HIT.get(), SoundSource.PLAYERS, 0.9F, 0.8F);
        if (getFirstPassenger() instanceof Player pilot) {
            pilot.displayClientMessage(Component.translatable("message.chevron.ship_crash",
                    String.format("%.0f", getHull()), String.format("%.0f", getMaxHull())), true);
            if (shieldBroken) {
                // Send this last so the pilot sees the shield failure first.
                pilot.displayClientMessage(Component.translatable("message.chevron.ship_shield_down"), true);
            }
        }
        if (isDisabled()) {
            ejectPassengers();
            level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, getX(), getY() + getBbHeight() * 0.5, getZ(),
                    1, 0.0, 0.0, 0.0, 0.0);
            level.playSound(null, getX(), getY(), getZ(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 1.0F, 0.7F);
        }
    }

    public boolean isCloaked() {
        return entityData.get(CLOAK);
    }

    public void setCloaked(boolean cloaked) {
        entityData.set(CLOAK, cloaked);
        if (!cloaked) {
            cloakDrainCounter = 0;
        }
    }

    /** Finds a ZPM with at least one charge unit in a player's inventory. */
    @Nullable
    private static ItemStack findZpm(Player player, int units) {
        if (player == null) {
            return null;
        }
        for (ItemStack stack : player.getInventory().items) {
            if (stack.is(ModItems.ZPM.get()) && com.chevron.mod.item.ZpmItem.getCharge(stack) >= units) {
                return stack;
            }
        }
        ItemStack offhand = player.getOffhandItem();
        if (offhand.is(ModItems.ZPM.get()) && com.chevron.mod.item.ZpmItem.getCharge(offhand) >= units) {
            return offhand;
        }
        return null;
    }

    /** Optional cloak mode: toggles the cloak and uses ZPM charge as the power cost. */
    public boolean toggleCloak(ServerPlayer pilot) {
        if (!ChevronConfig.SHIP_CLOAK_ENABLED.get()) {
            pilot.displayClientMessage(Component.translatable("message.chevron.ship_cloak_disabled"), true);
            return false;
        }
        if (isCloaked()) {
            setCloaked(false);
            pilot.displayClientMessage(Component.translatable("message.chevron.ship_cloak_off"), true);
            level().playSound(null, getX(), getY(), getZ(), SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 0.6F, 1.2F);
            return false;
        }
        int perSecond = ChevronConfig.SHIP_CLOAK_CHARGE_PER_SECOND.get();
        if (findZpm(pilot, perSecond) == null) {
            pilot.displayClientMessage(Component.translatable("message.chevron.ship_cloak_no_power"), true);
            return false;
        }
        setCloaked(true);
        pilot.displayClientMessage(Component.translatable("message.chevron.ship_cloak_on"), true);
        level().playSound(null, getX(), getY(), getZ(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.6F, 1.5F);
        return true;
    }

    private void tickCloak() {
        if (!isCloaked()) {
            return;
        }
        Player pilot = getControllingPassenger() instanceof Player player ? player : null;
        if (pilot == null) {
            return;
        }
        cloakDrainCounter++;
        if (cloakDrainCounter < 20) {
            return;
        }
        cloakDrainCounter = 0;
        int perSecond = ChevronConfig.SHIP_CLOAK_CHARGE_PER_SECOND.get();
        ItemStack zpm = findZpm(pilot, perSecond);
        if (zpm == null) {
            setCloaked(false);
            pilot.displayClientMessage(Component.translatable("message.chevron.ship_cloak_no_power"), true);
            return;
        }
        com.chevron.mod.gate.GatePower.drainZpm(zpm, perSecond);
    }

    /** Recharges the shield after the delay since the last hit. */
    public void tickShield() {
        if (shieldRegenCooldown > 0) {
            shieldRegenCooldown--;
            return;
        }
        if (!isDisabled() && getShield() < getMaxShield()) {
            float perTick = ChevronConfig.SHIP_SHIELD_REGEN_PER_SECOND.get() / 20.0F;
            setShield(getShield() + perTick);
        }
    }

    /** Fires one weapon shot at another entity's centre. */
    public boolean fireAt(Entity target) {
        if (fireCooldown > 0 || isDisabled() || target == null) {
            return false;
        }
        Vec3 from = new Vec3(getX(), getY() + getBbHeight() * 0.55, getZ());
        Vec3 aim = target.position().add(0.0, target.getBbHeight() * 0.5, 0.0);
        Vec3 direction = aim.subtract(from);
        double distance = direction.length();
        if (distance < 0.01) {
            return false;
        }
        direction = direction.scale(1.0 / distance);
        // Do not spawn the shot past the target at point-blank range.
        double offset = getBbWidth() * 0.5 + 0.4;
        offset = Math.min(offset, Math.max(0.05, distance - target.getBbWidth() * 0.5 - 0.2));
        Vec3 pos = from.add(direction.scale(offset));
        BulletEntity bullet = BulletEntity.createAt(level(), this, pos, direction, getKind().weaponDamage(), 3.2F, 50);
        level().addFreshEntity(bullet);
        if (level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.FLAME, pos.x, pos.y, pos.z, 3, 0.05, 0.05, 0.05, 0.01);
            serverLevel.sendParticles(ParticleTypes.SMOKE, pos.x, pos.y, pos.z, 3, 0.05, 0.05, 0.05, 0.01);
        }
        level().playSound(null, getX(), getY(), getZ(), getKind() == ShipKind.WRAITH_DART || getKind() == ShipKind.HIVE_SHIP
                ? SoundEvents.BLAZE_SHOOT : SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.PLAYERS, 1.0F, 0.8F);
        fireCooldown = WEAPON_COOLDOWN_TICKS;
        return true;
    }

    @Nullable
    private ShipEntity findAiTarget(ServerLevel level) {
        ShipEntity best = null;
        double bestDist = 32.0 * 32.0;
        for (ShipEntity other : level.getEntitiesOfClass(ShipEntity.class, getBoundingBox().inflate(32.0),
                e -> e != this && e.isAlive() && !e.isCloaked() && e.getControllingPassenger() instanceof Player)) {
            double d = distanceToSqr(other);
            if (d < bestDist) {
                bestDist = d;
                best = other;
            }
        }
        return best;
    }

    public SimpleContainer getCargo() {
        return cargo;
    }

    public int getFireCooldown() {
        return fireCooldown;
    }

    /**
     * Fires one weapon shot from the ship in the pilot's look direction.
     */
    public boolean fireWeapon(ServerPlayer pilot) {
        if (fireCooldown > 0 || isDisabled()) {
            return false;
        }
        Vec3 direction = pilot.getLookAngle();
        ShipKind kind = getKind();
        Vec3 pos = new Vec3(getX(), getY() + getBbHeight() * 0.55, getZ()).add(direction.scale(getBbWidth() * 0.5 + 0.4));
        BulletEntity bullet = BulletEntity.createAt(level(), this, pos, direction, kind.weaponDamage(), 3.2F, 50);
        level().addFreshEntity(bullet);
        if (level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.FLAME, pos.x, pos.y, pos.z, 3, 0.05, 0.05, 0.05, 0.01);
            serverLevel.sendParticles(ParticleTypes.SMOKE, pos.x, pos.y, pos.z, 3, 0.05, 0.05, 0.05, 0.01);
        }
        level().playSound(null, getX(), getY(), getZ(), kind == ShipKind.WRAITH_DART || kind == ShipKind.HIVE_SHIP
                ? SoundEvents.BLAZE_SHOOT : SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.PLAYERS, 1.0F, 0.8F);
        fireCooldown = WEAPON_COOLDOWN_TICKS;
        return true;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(KIND, ShipKind.DEATH_GLIDER.id());
        builder.define(HULL, 0.0F);
        builder.define(SHIELD, 0.0F);
        builder.define(SHIELD_FLASH, 0);
        builder.define(CLOAK, false);
        builder.define(DORMANT, false);
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        ShipKind kind = getKind();
        return EntityDimensions.scalable(kind.width(), kind.height());
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return passenger instanceof Player && getPassengers().size() < getKind().passengerSeats();
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (level().isClientSide) {
            return InteractionResult.sidedSuccess(true);
        }
        if (isDormant()) {
            if (level() instanceof ServerLevel serverLevel) {
                com.chevron.mod.gate.GateSavedData.get(serverLevel).discover("dormant_ship");
            }
            if (!com.chevron.mod.endgame.GeneTrait.canUseGeneLocked(player)) {
                if (player instanceof ServerPlayer serverPlayer) {
                    serverPlayer.displayClientMessage(Component.translatable("message.chevron.gene_locked"), true);
                }
                return InteractionResult.CONSUME;
            }
            setDormant(false);
            if (player instanceof ServerPlayer serverPlayer) {
                serverPlayer.displayClientMessage(Component.translatable("message.chevron.dormant_ship_woken"), false);
            }
            return InteractionResult.CONSUME;
        }
        if (player.isShiftKeyDown() && !getPassengers().contains(player)) {
            if (player instanceof ServerPlayer serverPlayer) {
                ShipCargoMenu.open(serverPlayer, this);
            }
            return InteractionResult.CONSUME;
        }
        ItemStack held = player.getMainHandItem();
        if (!getPassengers().contains(player)) {
            if (held.is(ModItems.SHIP_CLOAK.get())) {
                if (player instanceof ServerPlayer serverPlayer) {
                    toggleCloak(serverPlayer);
                }
                return InteractionResult.CONSUME;
            }
            if (held.is(ModItems.SHIP_HULL.get())) {
                if (repair(REPAIR_PER_HULL_BLOCK)) {
                    if (!player.getAbilities().instabuild) {
                        held.shrink(1);
                    }
                    if (player instanceof ServerPlayer serverPlayer) {
                        serverPlayer.displayClientMessage(Component.translatable("message.chevron.ship_repair_used",
                                String.format("%.0f", REPAIR_PER_HULL_BLOCK),
                                String.format("%.0f", getHull()), String.format("%.0f", getMaxHull())), true);
                        level().playSound(null, getX(), getY(), getZ(), SoundEvents.ANVIL_USE, SoundSource.PLAYERS, 0.6F, 1.4F);
                    }
                } else if (player instanceof ServerPlayer serverPlayer) {
                    serverPlayer.displayClientMessage(Component.translatable("message.chevron.ship_repair_full"), true);
                }
                return InteractionResult.CONSUME;
            }
            if (isDisabled()) {
                if (player instanceof ServerPlayer serverPlayer) {
                    serverPlayer.displayClientMessage(Component.translatable("message.chevron.ship_disabled"), true);
                }
                return InteractionResult.CONSUME;
            }
            if (getPassengers().size() >= getKind().passengerSeats()) {
                if (player instanceof ServerPlayer serverPlayer) {
                    serverPlayer.displayClientMessage(Component.translatable("message.chevron.ship_seat_full"), true);
                }
                return InteractionResult.CONSUME;
            }
            player.startRiding(this);
            player.displayClientMessage(Component.translatable("message.chevron.ship_controls", getKind().displayName()), true);
            return InteractionResult.CONSUME;
        }
        return InteractionResult.PASS;
    }

    @Nullable
    @Override
    public LivingEntity getControllingPassenger() {
        if (getFirstPassenger() instanceof Player player) {
            return player;
        }
        return null;
    }

    @Override
    protected void positionRider(Entity passenger, MoveFunction moveFunction) {
        int index = Math.max(0, getPassengers().indexOf(passenger));
        double side = index * 0.75;
        moveFunction.accept(passenger, getX() + side, getY() + getKind().riderOffset(), getZ());
        passenger.setYRot(getYRot());
        passenger.setYHeadRot(getYRot());
    }

    @Override
    public void onPassengerTurned(Entity passenger) {
        passenger.setYRot(getYRot());
    }

    @Override
    public void tick() {
        super.tick();
        this.yRotO = getYRot();
        this.xRotO = getXRot();
        int flash = entityData.get(SHIELD_FLASH);
        if (flash > 0) {
            entityData.set(SHIELD_FLASH, flash - 1);
        }
        if (isDormant()) {
            setDeltaMovement(Vec3.ZERO);
            return;
        }
        if (level().isClientSide) {
            return;
        }
        if (fireCooldown > 0) {
            fireCooldown--;
        }
        if (crashCooldown > 0) {
            crashCooldown--;
        }
        if (engineSoundCooldown > 0) {
            engineSoundCooldown--;
        }
        tickShield();
        tickCloak();
        com.chevron.mod.compat.AdAstraCompat.tickShipCabin(this);
        ShipKind kind = getKind();
        Player pilot = getControllingPassenger() instanceof Player player ? player : null;
        Vec3 motion = getDeltaMovement();
        if (Double.isNaN(motion.lengthSqr())) {
            motion = Vec3.ZERO;
        }
        ShipEntity aiTarget = null;
        if (pilot == null && hostile) {
            aiTarget = findAiTarget((ServerLevel) level());
            if (aiTarget != null) {
                Vec3 to = aiTarget.position().subtract(position());
                float targetYaw = (float) Math.toDegrees(Math.atan2(-to.x, to.z));
                float delta = Mth.clamp(Mth.wrapDegrees(targetYaw - getYRot()), -kind.turnSpeed(), kind.turnSpeed());
                setYRot(getYRot() + delta);
            }
        }
        float forward = pilot == null ? 0.0F : pilot.zza;
        float strafe = pilot == null ? 0.0F : pilot.xxa;
        if (pilot != null && Math.abs(strafe) > 0.05F) {
            setYRot(getYRot() + strafe * kind.turnSpeed());
        }
        double yawRad = getYRot() * (Math.PI / 180.0);
        Vec3 forwardVec = new Vec3(-Mth.sin((float) yawRad), 0.0, Mth.cos((float) yawRad));
        if (pilot != null) {
            if (forward > 0.01F) {
                motion = motion.add(forwardVec.scale(forward * kind.speed() * 0.085));
                motion = motion.add(0.0, kind.verticalSpeed() * 0.10, 0.0);
            } else if (forward < -0.01F) {
                motion = motion.add(forwardVec.scale(forward * kind.speed() * 0.035));
                motion = motion.add(0.0, -0.035, 0.0);
            } else {
                motion = motion.add(0.0, -0.015, 0.0);
            }
            if (pilot.isShiftKeyDown()) {
                motion = motion.add(0.0, -0.06, 0.0);
            }
        } else if (aiTarget != null) {
            double targetDistanceSqr = distanceToSqr(aiTarget);
            if (targetDistanceSqr < 6.0 * 6.0) {
                motion = motion.add(forwardVec.scale(-kind.speed() * 0.05));
            } else if (targetDistanceSqr > 10.0 * 10.0) {
                motion = motion.add(forwardVec.scale(kind.speed() * 0.05));
            }
            Vec3 to = aiTarget.position().subtract(position());
            motion = motion.add(0.0, Mth.clamp(to.y * 0.02, -0.05, 0.05), 0.0);
        } else {
            motion = motion.add(0.0, -0.035, 0.0);
        }
        if (aiTarget != null && distanceToSqr(aiTarget) < 28.0 * 28.0 && aiFireCooldown <= 0) {
            if (fireAt(aiTarget)) {
                aiFireCooldown = 30;
            }
        }
        if (aiFireCooldown > 0) {
            aiFireCooldown--;
        }
        motion = motion.scale(0.82);
        if (this.horizontalCollision) {
            motion = new Vec3(motion.x * 0.25, motion.y, motion.z * 0.25);
        }
        if (this.onGround() && motion.y < 0.0) {
            motion = new Vec3(motion.x, 0.0, motion.z);
        }
        double maxVertical = kind.verticalSpeed();
        motion = new Vec3(motion.x, Mth.clamp(motion.y, -maxVertical, maxVertical), motion.z);
        double approachSpeed = motion.length();
        setDeltaMovement(motion);
        move(MoverType.SELF, motion);
        if (this.onGround()) {
            setDeltaMovement(motion.x * 0.7, 0.0, motion.z * 0.7);
        }
        if ((this.horizontalCollision || this.onGround()) && approachSpeed > 0.45 && crashCooldown <= 0 && !isDisabled()) {
            crashCooldown = 20;
            float crashDamage = ChevronConfig.SHIP_CRASH_DAMAGE.get() * (float) Math.min(2.0, approachSpeed);
            hurtHull(crashDamage, (ServerLevel) level());
        }
        if (tickCount % 4 == 0 && motion.lengthSqr() > 0.09) {
            level().addParticle(ParticleTypes.CLOUD, getX() - forwardVec.x * 0.5, getY() + 0.2, getZ() - forwardVec.z * 0.5,
                    0.0, 0.02, 0.0);
        }
        if (pilot != null && motion.lengthSqr() > 0.04 && engineSoundCooldown <= 0) {
            engineSoundCooldown = 30;
            level().playSound(null, getX(), getY(), getZ(), ModSounds.SHIP_ENGINE.get(), SoundSource.PLAYERS,
                    0.35F + Math.min(0.35F, kind.width() * 0.05F), 0.8F + Math.min(0.5F, kind.width() * 0.06F));
        }
        if (level() instanceof ServerLevel serverLevel) {
            if (GateTravel.tryShipTravel(this, serverLevel)) {
                return;
            }
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        setKind(ShipKind.byId(tag.getString("ShipKind")));
        fireCooldown = tag.getInt("FireCooldown");
        if (tag.contains("Hull")) {
            setHull(tag.getFloat("Hull"));
        }
        if (tag.contains("Shield")) {
            setShield(tag.getFloat("Shield"));
        }
        hostile = tag.getBoolean("Hostile");
        setDormant(tag.getBoolean("Dormant"));
        setCloaked(tag.getBoolean("Cloaked"));
        shieldRegenCooldown = tag.getInt("ShieldRegenCooldown");
        if (level() != null && tag.contains("Cargo", 9)) {
            cargo.fromTag(tag.getList("Cargo", 10), level().registryAccess());
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putString("ShipKind", getKind().id());
        tag.putInt("FireCooldown", fireCooldown);
        tag.putFloat("Hull", getHull());
        tag.putFloat("Shield", getShield());
        tag.putBoolean("Hostile", hostile);
        tag.putBoolean("Dormant", isDormant());
        tag.putBoolean("Cloaked", isCloaked());
        tag.putInt("ShieldRegenCooldown", shieldRegenCooldown);
        tag.put("Cargo", cargo.createTag(level().registryAccess()));
    }
}
