package com.chevron.mod.block.entity;

import com.chevron.mod.block.CityShieldCoreBlock;
import com.chevron.mod.compat.ChevronEnergy;
import com.chevron.mod.compat.ChevronEnergyStorage;
import com.chevron.mod.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Ticks the Atlantis city shield zone. Active shields hurt hostile mobs within 24 blocks
 * and give players damage resistance.
 * When an FE source is adjacent, the core pulls FE once per tick into a buffer (at the
 * source's transfer rate). Raising costs 10,000 FE from the buffer and an active shield
 * drains 100 FE per second from it.
 */
public final class CityShieldBlockEntity extends BlockEntity {
    public static final double SHIELD_RADIUS = 24.0;

    private final ChevronEnergyStorage energy = new ChevronEnergyStorage(
            com.chevron.mod.ChevronConfig.SHIELD_CAPACITY.get(), 0, 0);
    @org.jetbrains.annotations.Nullable
    private java.util.UUID owner;
    @org.jetbrains.annotations.Nullable
    private String ownerName;
    private final Set<String> guests = new java.util.LinkedHashSet<>();
    private boolean keepLoaded;
    private boolean forcedChunk;
    private static final Map<ResourceKey<Level>, Set<BlockPos>> ACTIVE_SHIELDS = new ConcurrentHashMap<>();

    public CityShieldBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CITY_SHIELD_CORE.get(), pos, state);
    }

    public ChevronEnergyStorage getEnergyStorage() {
        return energy;
    }

    @org.jetbrains.annotations.Nullable
    public java.util.UUID getOwner() {
        return owner;
    }

    @org.jetbrains.annotations.Nullable
    public String getOwnerName() {
        return ownerName;
    }

    public void setOwner(ServerPlayer player) {
        if (player != null && owner == null) {
            owner = player.getUUID();
            ownerName = player.getGameProfile().getName();
            setChanged();
        }
    }

    public boolean canControl(net.minecraft.world.entity.player.Player player) {
        if (player == null) {
            return true;
        }
        if (owner == null || player.hasPermissions(2) || owner.equals(player.getUUID())) {
            return true;
        }
        return guests.stream().anyMatch(name -> name.equalsIgnoreCase(player.getGameProfile().getName()));
    }

    public List<String> getGuests() {
        return List.copyOf(guests);
    }

    public boolean addGuest(String name) {
        if (name == null || name.isBlank()) {
            return false;
        }
        boolean added = guests.add(name.trim());
        if (added) {
            setChanged();
        }
        return added;
    }

    public boolean removeGuest(String name) {
        boolean removed = guests.removeIf(g -> g.equalsIgnoreCase(name));
        if (removed) {
            setChanged();
        }
        return removed;
    }

    public boolean isKeepLoaded() {
        return keepLoaded;
    }

    public void setKeepLoaded(boolean keep) {
        this.keepLoaded = keep;
        if (!keep && forcedChunk && level instanceof ServerLevel server) {
            releaseChunk(server);
        }
        setChanged();
    }

    public boolean isChunkForced() {
        return forcedChunk;
    }

    private void holdChunk(ServerLevel server) {
        if (!forcedChunk) {
            var chunk = new net.minecraft.world.level.ChunkPos(worldPosition);
            server.setChunkForced(chunk.x, chunk.z, true);
            forcedChunk = true;
        }
    }

    private void releaseChunk(ServerLevel server) {
        if (forcedChunk) {
            var chunk = new net.minecraft.world.level.ChunkPos(worldPosition);
            server.setChunkForced(chunk.x, chunk.z, false);
            forcedChunk = false;
        }
    }

    public static void tick(Level level, BlockPos pos, BlockState state, CityShieldBlockEntity shield) {
        if (level.isClientSide) {
            return;
        }
        boolean active = state.getValue(CityShieldCoreBlock.ACTIVE);
        Set<BlockPos> activeSet = ACTIVE_SHIELDS.computeIfAbsent(level.dimension(), key -> ConcurrentHashMap.newKeySet());
        if (active) {
            activeSet.add(pos.immutable());
        } else {
            activeSet.remove(pos);
        }
        if (level instanceof ServerLevel server) {
            if (active && shield.keepLoaded) {
                shield.holdChunk(server);
            } else if (shield.forcedChunk) {
                shield.releaseChunk(server);
            }
        }
        int room = shield.energy.getMaxEnergyStored() - shield.energy.getEnergyStored();
        if (room > 0) {
            int pulled = ChevronEnergy.pull(level, pos, room, false);
            if (pulled > 0) {
                shield.energy.addEnergy(pulled);
                shield.setChanged();
            }
        }
        if (!active) {
            return;
        }
        if (level.getGameTime() % 20L != 0L) {
            return;
        }
        if (!(level instanceof ServerLevel server)) {
            return;
        }
        if (!drainSecond(server, pos, state, shield)) {
            return;
        }
        AABB area = new AABB(pos).inflate(SHIELD_RADIUS);
        clearProjectiles(server, area);
        for (LivingEntity living : server.getEntitiesOfClass(LivingEntity.class, area, LivingEntity::isAlive)) {
            if (living instanceof Enemy) {
                living.hurt(server.damageSources().magic(), 2.0F);
            } else if (living instanceof ServerPlayer player) {
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 60, 0, true, false, false));
            }
        }
        server.sendParticles(ParticleTypes.END_ROD, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5,
                10, 5.0, 0.5, 5.0, 0.0);
    }

    /**
     * Discards every live projectile inside the box. Returns how many were removed.
     */
    public static int clearProjectiles(ServerLevel server, AABB area) {
        int removed = 0;
        for (Projectile projectile : server.getEntitiesOfClass(Projectile.class, area, Projectile::isAlive)) {
            projectile.discard();
            server.sendParticles(ParticleTypes.END_ROD, projectile.getX(), projectile.getY(), projectile.getZ(),
                    6, 0.1, 0.1, 0.1, 0.02);
            removed++;
        }
        return removed;
    }

    /**
     * True when the point is inside the 24-block zone of a raised city shield.
     */
    public static boolean isShielded(Level level, Vec3 point) {
        Set<BlockPos> positions = ACTIVE_SHIELDS.get(level.dimension());
        if (positions == null) {
            return false;
        }
        for (BlockPos pos : positions) {
            BlockState state = level.getBlockState(pos);
            if (!state.is(com.chevron.mod.registry.ModBlocks.CITY_SHIELD_CORE.get())
                    || !state.getValue(CityShieldCoreBlock.ACTIVE)) {
                positions.remove(pos);
                continue;
            }
            if (pos.getCenter().distanceTo(point) <= SHIELD_RADIUS) {
                return true;
            }
        }
        return false;
    }

    /**
     * Stops arrows and other projectiles that hit inside an active city shield.
     */
    public static void onProjectileImpact(ProjectileImpactEvent event) {
        Projectile projectile = event.getProjectile();
        if (!(projectile.level() instanceof ServerLevel server)) {
            return;
        }
        Vec3 hit = event.getRayTraceResult().getLocation();
        if (isShielded(server, hit)) {
            event.setCanceled(true);
            projectile.discard();
            server.sendParticles(ParticleTypes.END_ROD, hit.x, hit.y, hit.z, 6, 0.1, 0.1, 0.1, 0.02);
        }
    }

    public static Component outOfPowerMessage() {
        return Component.translatable("message.chevron.shield_out_of_power");
    }

    /**
     * One second of shield upkeep. Drains 100 FE from the buffer when an adjacent FE source
     * exists. If the buffer cannot pay, lowers the shield and tells nearby players.
     * Returns true when the shield stays up.
     */
    public static boolean drainSecond(ServerLevel server, BlockPos pos, BlockState state, CityShieldBlockEntity shield) {
        int drain = com.chevron.mod.ChevronConfig.SHIELD_DRAIN_PER_SECOND.get();
        if (ChevronEnergy.hasAdjacentFeSource(server, pos)) {
            if (shield.energy.getEnergyStored() < drain) {
                server.setBlock(pos, state.setValue(CityShieldCoreBlock.ACTIVE, false), 3);
                Set<BlockPos> set = ACTIVE_SHIELDS.get(server.dimension());
                if (set != null) {
                    set.remove(pos);
                }
                for (ServerPlayer player : server.getEntitiesOfClass(ServerPlayer.class, new AABB(pos).inflate(32.0))) {
                    player.displayClientMessage(outOfPowerMessage(), true);
                }
                return false;
            }
            shield.energy.useEnergy(drain);
            shield.setChanged();
        }
        return true;
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        energy.setEnergy(tag.getInt("Energy"));
        owner = tag.contains("Owner") ? java.util.UUID.fromString(tag.getString("Owner")) : null;
        ownerName = tag.contains("OwnerName") ? tag.getString("OwnerName") : null;
        guests.clear();
        var list = tag.getList("Guests", net.minecraft.nbt.Tag.TAG_STRING);
        for (int i = 0; i < list.size(); i++) {
            guests.add(list.getString(i));
        }
        keepLoaded = tag.getBoolean("KeepLoaded");
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Energy", energy.getEnergyStored());
        if (owner != null) {
            tag.putString("Owner", owner.toString());
        }
        if (ownerName != null) {
            tag.putString("OwnerName", ownerName);
        }
        var list = new net.minecraft.nbt.ListTag();
        for (String guest : guests) {
            list.add(net.minecraft.nbt.StringTag.valueOf(guest));
        }
        tag.put("Guests", list);
        tag.putBoolean("KeepLoaded", keepLoaded);
    }
}
