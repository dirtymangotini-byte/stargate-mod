package com.chevron.mod.block.entity;

import com.chevron.mod.ChevronConfig;
import com.chevron.mod.block.StargateBlock;
import com.chevron.mod.gate.Abydos;
import com.chevron.mod.gate.Celestis;
import com.chevron.mod.gate.Chulak;
import com.chevron.mod.gate.Destiny;
import com.chevron.mod.gate.Cimmeria;
import com.chevron.mod.gate.Dakara;
import com.chevron.mod.gate.DialFeedback;
import com.chevron.mod.gate.GateAddress;
import com.chevron.mod.gate.GateAddresses;
import com.chevron.mod.gate.GateNetwork;
import com.chevron.mod.gate.GatePower;
import com.chevron.mod.gate.GateSavedData;
import com.chevron.mod.gate.GateState;
import com.chevron.mod.gate.GateTravel;
import com.chevron.mod.gate.Langara;
import com.chevron.mod.gate.Lantea;
import com.chevron.mod.gate.Othala;
import com.chevron.mod.registry.ModBlockEntities;
import com.chevron.mod.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;

/**
 * Gate logic: address check, chevron lock sequence, kawoosh, wormhole link, iris, travel.
 */
public final class StargateBlockEntity extends BlockEntity {
    private static final int DIAL_START_DELAY = 10;
    private static final int TICKS_PER_CHEVRON = 25;
    private static final int DIAL_END_DELAY = 20;
    private static final int KAWOOSH_TICKS = 30;
    private static final int INCOMING_TICKS = 50;
    private static final int SHUTDOWN_WARNING_TICKS = 80;

    private GateState state = GateState.IDLE;
    private int dialTicks;
    private int lockedChevrons;
    private int kawooshTicks;
    private int activeTicks;
    private int[] dialSymbols = new int[0];
    @Nullable
    private BlockPos linkPos;
    @Nullable
    private ResourceKey<Level> linkDim;
    private boolean irisClosed;
    private int irisTier = 1;
    private int irisOpenness = 15;
    private int irisHeat;
    private boolean shieldActive;
    private String irisCode = "SGC-1";
    private int lastRedstoneSignal;
    private boolean chalked;
    @Nullable
    private Direction frameFacing;
    private boolean incoming;
    private boolean warned;
    private boolean forcedLinkChunk;
    private boolean syncNow = true;
    private int rippleTicks;
    private int gateEnergy;
    private int autoCloseTicks;
    private int sustainCost;
    private boolean energyPayer;
    private boolean returnBlocked;
    private boolean outgoingOneWay;
    private int slowCloseTicks = -1;
    private boolean finishingSlowClose;

    public StargateBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.STARGATE.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, StargateBlockEntity gate) {
        if (level.isClientSide) {
            return;
        }
        if (gate.rippleTicks > 0) {
            gate.rippleTicks--;
            if (gate.rippleTicks % 4 == 0) {
                gate.syncNow = true;
            }
        }
        switch (gate.state) {
            case IDLE -> {
                // Nothing to tick.
            }
            case DIALING -> gate.tickDialing(level, pos);
            case OPENING -> gate.tickOpening(level, pos);
            case ACTIVE -> gate.tickActive(level);
        }
        if (!level.isClientSide) {
            if (gate.state == GateState.IDLE && gate.irisTier > 0 && gate.irisHeat > 0 && level.getGameTime() % 20L == 0L) {
                gate.irisHeat = Math.max(0, gate.irisHeat - com.chevron.mod.ChevronConfig.IRIS_COOL_PER_SECOND.get());
            }
            boolean animating = gate.state == GateState.DIALING && gate.dialTicks % 2 == 0;
            if (gate.syncNow || animating) {
                gate.syncNow = false;
                gate.setChanged();
                level.sendBlockUpdated(pos, state, state, Block.UPDATE_CLIENTS);
            }
        }
    }

    private void tickDialing(Level level, BlockPos pos) {
        dialTicks++;
        if (incoming) {
            // Incoming wormhole: chevrons lock on quickly, warning sound, then kawoosh.
            int wanted = Math.min(dialSymbols.length, Math.max(0, dialTicks / 6));
            if (wanted > lockedChevrons) {
                lockedChevrons = wanted;
                playSound(ModSounds.GATE_CHEVRON.get(), 0.7F, 1.15F);
                syncNow = true;
            }
            if (dialTicks >= INCOMING_TICKS) {
                finishIncoming();
            }
            return;
        }
        int wanted = Math.min(dialSymbols.length, Math.max(0, (dialTicks - DIAL_START_DELAY) / TICKS_PER_CHEVRON));
        if (wanted > lockedChevrons) {
            lockedChevrons = wanted;
            playSound(ModSounds.GATE_CHEVRON.get(), 0.8F, 1.15F);
            syncNow = true;
        }
        int finish = DIAL_START_DELAY + dialSymbols.length * TICKS_PER_CHEVRON + DIAL_END_DELAY;
        if (dialTicks >= finish) {
            openWormhole();
        }
    }

    private void finishIncoming() {
        this.state = GateState.OPENING;
        this.incoming = false;
        this.kawooshTicks = 0;
        this.lockedChevrons = dialSymbols.length;
        this.activeTicks = 0;
        setLit(true);
        playSound(ModSounds.GATE_OPEN.get(), 1.4F, 1.0F);
        syncNow = true;
        setChanged();
    }

    private void tickOpening(Level level, BlockPos pos) {
        kawooshTicks++;
        if (level instanceof ServerLevel serverLevel) {
            spawnVortexParticles(serverLevel, pos);
        }
        if (kawooshTicks >= KAWOOSH_TICKS) {
            state = GateState.ACTIVE;
            activeTicks = 0;
            warned = false;
            syncNow = true;
        }
    }

    private void spawnVortexParticles(ServerLevel level, BlockPos pos) {
        Direction facing = getBlockState().getValue(StargateBlock.FACING);
        double nx = facing.getStepX();
        double nz = facing.getStepZ();
        double cx = pos.getX() + 0.5 + nx * 1.15;
        double cy = pos.getY() + 2.0;
        double cz = pos.getZ() + 0.5 + nz * 1.15;
        double sideX = Math.abs(-nz);
        double sideZ = Math.abs(nx);
        double spread = 1.7;
        level.sendParticles(ParticleTypes.REVERSE_PORTAL, cx, cy, cz, 8,
                sideX * spread + 0.15, 1.3, sideZ * spread + 0.15, 0.03);
        level.sendParticles(ParticleTypes.END_ROD, cx + nx * 0.3, cy, cz + nz * 0.3, 3,
                sideX * spread * 0.7 + 0.1, 1.0, sideZ * spread * 0.7 + 0.1, 0.02);
        if (kawooshTicks % 4 == 0) {
            level.sendParticles(ParticleTypes.CLOUD, cx + nx * 0.5, cy, cz + nz * 0.5, 2,
                    sideX * 0.8 + 0.1, 0.8, sideZ * 0.8 + 0.1, 0.02);
        }
    }

    private void tickActive(Level level) {
        activeTicks++;
        if (slowCloseTicks >= 0) {
            slowCloseTicks--;
            if (slowCloseTicks <= 0) {
                finishingSlowClose = true;
                try {
                    close(true, true);
                } finally {
                    finishingSlowClose = false;
                }
            }
            return;
        }
        if (energyPayer && sustainCost > 0 && level instanceof ServerLevel serverLevel) {
            if (!com.chevron.mod.gate.GateEnergy.paySustain(serverLevel, worldPosition, this)) {
                if (serverLevel.getBlockEntity(worldPosition) == this) {
                    GateSavedData.get(serverLevel).addLog("Closed: no power at "
                            + serverLevel.dimension().location() + " " + worldPosition.toShortString());
                }
                close(true, true);
                return;
            }
        }
        GateTravel.tick(this);
        if (activeTicks % 8 == 0 && level instanceof ServerLevel serverLevel) {
            spawnActiveParticles(serverLevel, worldPosition);
        }
        int openTicks = getEffectiveOpenTicks();
        if (openTicks <= 0) {
            return;
        }
        if (!warned && openTicks > SHUTDOWN_WARNING_TICKS && activeTicks >= openTicks - SHUTDOWN_WARNING_TICKS) {
            warned = true;
            playSound(ModSounds.GATE_SHUTDOWN.get(), 0.8F, 1.25F);
        }
        if (activeTicks >= openTicks) {
            close(true, true);
        }
    }

    private void spawnActiveParticles(ServerLevel level, BlockPos pos) {
        Direction facing = getBlockState().getValue(StargateBlock.FACING);
        double nx = facing.getStepX();
        double nz = facing.getStepZ();
        double cx = pos.getX() + 0.5 + nx * 1.20;
        double cy = pos.getY() + 2.0;
        double cz = pos.getZ() + 0.5 + nz * 1.20;
        double sideX = Math.abs(-nz);
        double sideZ = Math.abs(nx);
        level.sendParticles(ParticleTypes.PORTAL, cx, cy, cz, 3,
                sideX * 1.2 + 0.1, 1.0, sideZ * 1.2 + 0.1, 0.02);
        int color = glowColor();
        level.sendParticles(new net.minecraft.core.particles.DustParticleOptions(
                        new org.joml.Vector3f(((color >> 16) & 255) / 255.0F, ((color >> 8) & 255) / 255.0F,
                                (color & 255) / 255.0F), 1.2F),
                cx, cy, cz, 6, sideX * 1.3 + 0.1, 1.3, sideZ * 1.3 + 0.1, 0.01);
    }

    /** Marks a short arrival or departure ripple on the event horizon. */
    public void ripple() {
        this.rippleTicks = 20;
        this.syncNow = true;
        setChanged();
    }

    public int getRippleTicks() {
        return rippleTicks;
    }

    /**
     * Starts a dial sequence. Returns null on success, or a translation key for the failure.
     */
    @Nullable
    public String startDial(GateAddress address, int[] symbols) {
        return startDial(address, symbols, null);
    }

    /**
     * Starts a dial sequence for a player. Checks gate lockdown on this gate and the target.
     * A null player is used by redstone or internal dialling and is blocked by a lockdown.
     */
    @Nullable
    public String startDial(GateAddress address, int[] symbols, @Nullable ServerPlayer dialler) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return "message.chevron.no_gate_nearby";
        }
        if (!GateAddresses.validSymbols(symbols) || !address.matches(symbols)) {
            return symbols != null && symbols.length == 9
                    ? "message.chevron.invalid_nine_chevron" : "message.chevron.invalid_address";
        }
        if (isSupergate()) {
            if (!com.chevron.mod.gate.Supergate.isComplete(serverLevel, worldPosition)) {
                return "message.chevron.supergate_incomplete";
            }
            if (symbols.length != 9) {
                return "message.chevron.supergate_nine_only";
            }
        }
        if (state != GateState.IDLE) {
            return "message.chevron.gate_busy";
        }
        if (shieldActive && !(dialler != null && hasBypass(dialler))) {
            return "message.chevron.shield_blocked";
        }
        GateSavedData saved = GateSavedData.get(serverLevel);
        if (dialler != null) {
            saved.setOwnerIfAbsent(serverLevel, worldPosition, dialler);
        }
        if (!saved.canUse(serverLevel, worldPosition, dialler)) {
            return "message.chevron.gate_locked";
        }
        MinecraftServer server = serverLevel.getServer();
        ServerLevel targetLevel = server.getLevel(address.dimension());
        if (targetLevel == null) {
            return "message.chevron.no_target_gate";
        }
        BlockPos targetPos;
        if (Abydos.isAbydos(address.dimension())) {
            targetPos = Abydos.ensureGate(targetLevel);
        } else if (Chulak.isChulak(address.dimension())) {
            targetPos = Chulak.ensureGate(targetLevel);
        } else if (Dakara.isDakara(address.dimension())) {
            targetPos = Dakara.ensureGate(targetLevel);
        } else if (Cimmeria.isCimmeria(address.dimension())) {
            targetPos = Cimmeria.ensureGate(targetLevel);
        } else if (Langara.isLangara(address.dimension())) {
            targetPos = Langara.ensureGate(targetLevel);
        } else if (Lantea.isLantea(address.dimension())) {
            targetPos = Lantea.ensureGate(targetLevel);
        } else if (Othala.isOthala(address.dimension())) {
            targetPos = Othala.ensureGate(targetLevel);
        } else if (Celestis.isCelestis(address.dimension())) {
            targetPos = Celestis.ensureGate(targetLevel);
        } else if (Destiny.isDestiny(address.dimension())) {
            targetPos = Destiny.ensureGate(targetLevel);
        } else if (com.chevron.mod.world.Ignis.isIgnis(address.dimension())) {
            targetPos = com.chevron.mod.world.Ignis.ensureGate(targetLevel);
        } else if (com.chevron.mod.world.Tempest.isTempest(address.dimension())) {
            targetPos = com.chevron.mod.world.Tempest.ensureGate(targetLevel);
        } else if (com.chevron.mod.world.Expedition.isExpedition(address.dimension())) {
            targetPos = com.chevron.mod.world.Expedition.ensureGate(targetLevel);
        } else if (com.chevron.mod.api.ChevronApi.gate(address.id()) != null) {
            targetPos = saved.find(targetLevel);
        } else {
            targetPos = saved.find(targetLevel);
        }
        GateSavedData targetSaved = GateSavedData.get(targetLevel);
        targetPos = GateNetwork.pickPreferred(targetLevel, targetSaved, targetPos,
                worldPosition, serverLevel.dimension());
        if (targetPos == null || !(targetLevel.getBlockEntity(targetPos) instanceof StargateBlockEntity other)) {
            return "message.chevron.no_target_gate";
        }
        DialFeedback rule = GateNetwork.validate(GateNetwork.GateKind.of(getBlockState()),
                GateNetwork.GateKind.of(other.getBlockState()), serverLevel.dimension(),
                targetLevel.dimension(), symbols.length);
        if (rule != null) {
            return rule.messageKey();
        }
        if (targetSaved.isAddressFilter(targetLevel, targetPos) && address.id().startsWith("gen_")) {
            return DialFeedback.ADDRESS_FILTERED.messageKey();
        }
        if (!targetSaved.canUse(targetLevel, targetPos, dialler)) {
            return "message.chevron.gate_locked";
        }
        if (other.state != GateState.IDLE) {
            return "message.chevron.destination_busy";
        }
        if (other.isIrisClosed() && ChevronConfig.IRIS_BLOCKS_DIAL.get()) {
            return "message.chevron.iris_closed";
        }
        if (other.isShieldActive() && !(dialler != null && hasBypass(dialler))) {
            return "message.chevron.shield_blocked";
        }
        GateReleased: {
            // Placeholder block keeps the control flow readable; nothing to do.
        }
        if (ChevronConfig.GATE_CHUNK_LOAD.get()) {
            // Load the destination chunk before the dial starts so the far gate can tick.
            targetLevel.getChunkAt(targetPos);
        }
        if (targetSaved.isZpmOnly(targetLevel, targetPos)) {
            ItemStack zpm = dialler == null ? null : GatePower.findChargedZpm(dialler);
            if (zpm != null) {
                GatePower.drainZpm(zpm);
            } else {
                var hub = com.chevron.mod.block.entity.ZpmHubBlockEntity.nearest(serverLevel, worldPosition,
                        ChevronConfig.GATE_ENERGY_HUB_RANGE.get());
                int neededFe = GatePower.ZPM_COST * com.chevron.mod.compat.ZpmCharging.fePerChargeUnit();
                if (hub == null || !hub.canPay(neededFe)) {
                    return "message.chevron.zpm_required";
                }
                hub.drawFe(neededFe);
            }
        }
        if (isSupergate()) {
            if (!com.chevron.mod.gate.GatePower.payZpmCost(dialler, serverLevel, worldPosition,
                    ChevronConfig.SUPERGATE_ZPM_COST.get())) {
                return "message.chevron.supergate_zpm_required";
            }
        }
        int dialCost = ChevronConfig.GATE_DIAL_FE_COST.get();
        if (dialCost > 0 && !GatePower.payDialCost(serverLevel, worldPosition, this, dialCost)) {
            return "message.chevron.not_enough_power";
        }
        if (!com.chevron.mod.gate.GateEnergy.payOpen(serverLevel, worldPosition, this,
                targetLevel, targetPos, other, symbols.length)) {
            return "message.chevron.not_enough_power";
        }
        this.sustainCost = com.chevron.mod.gate.GateEnergy.sustainCost(serverLevel, worldPosition,
                targetLevel, targetPos, symbols.length);
        this.energyPayer = this.sustainCost > 0;
        this.autoCloseTicks = com.chevron.mod.block.entity.DhdBlockEntity.autoCloseTicksNear(serverLevel, worldPosition);
        this.outgoingOneWay = ChevronConfig.GATE_ONE_WAY.get() || saved.isOneWay(serverLevel, worldPosition);
        // Generated worlds get a village, a Cartouche and a civilization at the far gate.
        if (address.id().startsWith("gen_")) {
            com.chevron.mod.gate.GeneratedWorlds.Planet planet =
                    com.chevron.mod.gate.GeneratedWorlds.fromSymbols(symbols);
            saved.storeGenerated(planet);
            saved.discover(planet.key());
            if (targetLevel.getBlockState(targetPos).hasProperty(StargateBlock.FACING)) {
                com.chevron.mod.gate.PlanetVillage.ensure(targetLevel, targetPos,
                        targetLevel.getBlockState(targetPos).getValue(StargateBlock.FACING), planet);
            }
        }

        this.state = GateState.DIALING;
        this.incoming = false;
        this.dialTicks = 0;
        this.lockedChevrons = 0;
        this.kawooshTicks = 0;
        this.activeTicks = 0;
        this.warned = false;
        this.dialSymbols = symbols.clone();
        this.linkPos = targetPos.immutable();
        this.linkDim = address.dimension();
        setLit(false);
        playSound(ModSounds.GATE_DIAL.get(), 1.0F, 1.0F);
        saved.addLog("Dial " + address.id() + " from " + serverLevel.dimension().location() + " "
                + worldPosition.toShortString() + " by " + (dialler == null ? "redstone" : dialler.getGameProfile().getName()));
        com.chevron.mod.compat.FtbQuestsCompat.onDial(serverLevel, worldPosition, address.id());
        syncNow = true;
        setChanged();
        return null;
    }

    private void openWormhole() {
        if (!(level instanceof ServerLevel serverLevel) || linkPos == null || linkDim == null) {
            resetToIdle();
            return;
        }
        ServerLevel target = serverLevel.getServer().getLevel(linkDim);
        if (target == null || !(target.getBlockEntity(linkPos) instanceof StargateBlockEntity other)) {
            resetToIdle();
            return;
        }
        this.state = GateState.OPENING;
        this.incoming = false;
        this.kawooshTicks = 0;
        this.lockedChevrons = dialSymbols.length;
        this.activeTicks = 0;
        this.warned = false;
        this.sustainCost = com.chevron.mod.gate.GateEnergy.sustainCost(serverLevel, worldPosition,
                target, linkPos, dialSymbols.length);
        this.energyPayer = this.sustainCost > 0;
        other.energyPayer = false;
        other.sustainCost = 0;
        setLit(true);
        playSound(ModSounds.GATE_OPEN.get(), 1.4F, 1.0F);
        // Keep the destination chunk loaded so the receiving gate can tick through
        // incoming, opening and active even when no player is near it.
        if (ChevronConfig.GATE_CHUNK_LOAD.get()) {
            this.forcedLinkChunk = true;
            setLinkChunkForced(true);
            target.getChunkAt(linkPos);
        }
        other.beginIncoming(worldPosition.immutable(), serverLevel.dimension(), dialSymbols.length, dialSymbols, outgoingOneWay);
        GateSavedData targetData = GateSavedData.get(target);
        targetData.addUsage(target, linkPos);
        targetData.addLog("Incoming from " + serverLevel.dimension().location() + " "
                + worldPosition.toShortString());
        syncNow = true;
    }

    private void setLinkChunkForced(boolean forced) {
        if (!(level instanceof ServerLevel serverLevel) || linkPos == null || linkDim == null) {
            return;
        }
        ServerLevel target = serverLevel.getServer().getLevel(linkDim);
        if (target == null) {
            return;
        }
        ChunkPos chunk = new ChunkPos(linkPos);
        target.setChunkForced(chunk.x, chunk.z, forced);
    }

    private void beginIncoming(BlockPos origin, ResourceKey<Level> originDim, int chevrons, int[] symbols, boolean oneWay) {
        this.state = GateState.DIALING;
        this.incoming = true;
        this.returnBlocked = oneWay;
        this.dialTicks = 0;
        this.kawooshTicks = 0;
        this.activeTicks = 0;
        this.lockedChevrons = 0;
        this.warned = false;
        this.sustainCost = 0;
        this.energyPayer = false;
        this.dialSymbols = symbols == null ? new int[0] : symbols.clone();
        this.linkPos = origin;
        this.linkDim = originDim;
        setLit(false);
        // Incoming wormhole warning: sound plus a flash of chevron locks.
        level.playSound(null, worldPosition, ModSounds.GATE_INCOMING.get(), SoundSource.BLOCKS, 1.3F, 1.0F);
        syncNow = true;
        setChanged();
    }

    public void close(boolean notifyPartner, boolean playCloseSound) {
        if (state == GateState.IDLE) {
            return;
        }
        if (isSupergate() && !finishingSlowClose && slowCloseTicks < 0 && state == GateState.ACTIVE) {
            slowCloseTicks = Math.max(1, ChevronConfig.SUPERGATE_CLOSE_TICKS.get());
            playSound(ModSounds.GATE_SHUTDOWN.get(), 1.0F, 0.6F);
            syncNow = true;
            setChanged();
            return;
        }
        boolean orlin = getBlockState().is(com.chevron.mod.registry.ModBlocks.ORLIN_GATE.get());
        BlockPos partnerPos = linkPos;
        ResourceKey<Level> partnerDim = linkDim;
        boolean wasOpen = state != GateState.IDLE;
        if (wasOpen && level instanceof ServerLevel serverLevel) {
            GateSavedData.get(serverLevel).addLog("Close at " + serverLevel.dimension().location() + " "
                    + worldPosition.toShortString());
        }
        resetToIdle();
        if (playCloseSound) {
            playSound(ModSounds.GATE_SHUTDOWN.get(), 0.9F, 0.85F);
            playSound(ModSounds.GATE_CLOSE.get(), 1.0F, 1.0F);
        }
        if (notifyPartner && wasOpen && partnerPos != null && partnerDim != null
                && level instanceof ServerLevel serverLevel) {
            ServerLevel otherLevel = serverLevel.getServer().getLevel(partnerDim);
            if (otherLevel != null
                    && otherLevel.getBlockEntity(partnerPos) instanceof StargateBlockEntity other
                    && other != this) {
                other.close(false, true);
            }
        }
        if (orlin && level instanceof ServerLevel serverLevel
                && serverLevel.getBlockState(worldPosition).is(com.chevron.mod.registry.ModBlocks.ORLIN_GATE.get())) {
            // The Orlin gate is one-use: remove it after the first wormhole closes.
            serverLevel.setBlock(worldPosition, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3);
        }
    }

    private void resetToIdle() {
        if (forcedLinkChunk) {
            setLinkChunkForced(false);
            forcedLinkChunk = false;
        }
        this.state = GateState.IDLE;
        this.incoming = false;
        this.dialTicks = 0;
        this.lockedChevrons = 0;
        this.kawooshTicks = 0;
        this.activeTicks = 0;
        this.warned = false;
        this.dialSymbols = new int[0];
        this.linkPos = null;
        this.linkDim = null;
        this.returnBlocked = false;
        this.outgoingOneWay = false;
        this.autoCloseTicks = 0;
        this.sustainCost = 0;
        this.energyPayer = false;
        this.slowCloseTicks = -1;
        setLit(false);
        syncNow = true;
        setChanged();
    }

    public void onGateBroken() {
        close(true, false);
    }

    public void toggleIris() {
        moveIris(!irisClosed);
    }

    /** Public gate iris openness: 0 closed to 15 open. */
    public int getIrisOpenness() {
        return irisOpenness;
    }

    public void setIrisOpenness(int openness) {
        int clamped = Math.max(0, Math.min(15, openness));
        if (clamped == irisOpenness) {
            return;
        }
        irisOpenness = clamped;
        irisClosed = irisOpenness < ChevronConfig.IRIS_OPEN_THRESHOLD.get();
        syncNow = true;
        setChanged();
        if (level instanceof ServerLevel serverLevel) {
            com.chevron.mod.compat.FtbQuestsCompat.onIris(serverLevel, worldPosition, irisOpenness);
        }
    }

    /** Redstone signal sets the iris openness from 0 to 15. */
    public void applyRedstoneIris(int signal) {
        setIrisOpenness(signal);
    }

    /** Applies a changed neighbour redstone signal to the iris. */
    public void applyRedstoneFromNeighbor(int signal) {
        int clamped = Math.max(0, Math.min(15, signal));
        if (clamped == lastRedstoneSignal) {
            return;
        }
        lastRedstoneSignal = clamped;
        applyRedstoneIris(clamped);
    }

    private boolean moveIris(boolean close) {
        if (irisTier <= 0 || irisOpenness == (close ? 0 : 15)) {
            return false;
        }
        irisOpenness = close ? 0 : 15;
        irisClosed = irisOpenness < ChevronConfig.IRIS_OPEN_THRESHOLD.get();
        int maxHeat = getIrisMaxHeat();
        irisHeat += ChevronConfig.IRIS_HEAT_PER_MOVE.get();
        boolean burnedOut = irisHeat >= maxHeat;
        if (burnedOut) {
            irisTier = 0;
            irisHeat = 0;
            irisOpenness = 15;
            irisClosed = false;
        }
        syncNow = true;
        setChanged();
        if (level instanceof ServerLevel serverLevel) {
            com.chevron.mod.compat.FtbQuestsCompat.onIris(serverLevel, worldPosition, irisOpenness);
            if (burnedOut) {
                serverLevel.playSound(null, worldPosition, ModSounds.GATE_SHUTDOWN.get(), SoundSource.BLOCKS, 0.8F, 1.4F);
                GateSavedData.get(serverLevel).addLog("Iris emitter burned out at "
                        + serverLevel.dimension().location() + " " + worldPosition.toShortString());
            }
        }
        return burnedOut;
    }

    public int getIrisTier() {
        return irisTier;
    }

    public int getIrisMaxHeat() {
        return irisTier <= 1 ? ChevronConfig.IRIS_BASIC_MAX_HEAT.get() : ChevronConfig.IRIS_ADVANCED_MAX_HEAT.get();
    }

    public int getIrisHeat() {
        return irisHeat;
    }

    public void installIris(int tier) {
        irisTier = Math.max(0, Math.min(3, tier));
        irisHeat = 0;
        irisOpenness = 0;
        irisClosed = true;
        syncNow = true;
        setChanged();
        if (level instanceof ServerLevel serverLevel) {
            com.chevron.mod.compat.FtbQuestsCompat.onIris(serverLevel, worldPosition, 0);
        }
    }

    public boolean isShieldActive() {
        return shieldActive;
    }

    public void setShieldActive(boolean active) {
        if (shieldActive == active) {
            return;
        }
        shieldActive = active;
        syncNow = true;
        setChanged();
        if (level instanceof ServerLevel serverLevel) {
            com.chevron.mod.compat.FtbQuestsCompat.onShield(serverLevel, worldPosition, active);
        }
    }

    public boolean toggleShield() {
        setShieldActive(!shieldActive);
        return shieldActive;
    }

    public boolean hasBypass(net.minecraft.world.entity.player.Player player) {
        if (player == null) {
            return false;
        }
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            if (player.getInventory().getItem(i).is(com.chevron.mod.registry.ModItems.SHIELD_BYPASS.get())) {
                return true;
            }
        }
        return player.getOffhandItem().is(com.chevron.mod.registry.ModItems.SHIELD_BYPASS.get());
    }

    public String getIrisCode() {
        return irisCode;
    }

    public void setIrisCode(String code) {
        if (code != null && !code.isBlank()) {
            irisCode = code.trim();
            setChanged();
        }
    }

    /** GDO result: accept, close or deny. */
    public String evaluateGdo(String code, boolean closeRequest) {
        if (code == null || !code.equals(irisCode)) {
            return "deny";
        }
        if (irisTier <= 0) {
            return "deny";
        }
        if (closeRequest) {
            moveIris(true);
            return "close";
        }
        moveIris(false);
        return "accept";
    }

    private void setLit(boolean lit) {
        if (level == null) {
            return;
        }
        BlockState current = getBlockState();
        if (current.hasProperty(StargateBlock.LIT) && current.getValue(StargateBlock.LIT) != lit) {
            level.setBlock(worldPosition, current.setValue(StargateBlock.LIT, lit), Block.UPDATE_CLIENTS);
        }
    }

    private void playSound(net.minecraft.sounds.SoundEvent sound, float volume, float pitch) {
        if (level != null) {
            int variant = getBlockState().hasProperty(StargateBlock.VARIANT)
                    ? getBlockState().getValue(StargateBlock.VARIANT) : 0;
            level.playSound(null, worldPosition, sound, SoundSource.BLOCKS, volume, pitch * (1.0F + 0.05F * variant));
        }
    }

    @Nullable
    public Direction getFrameFacing() {
        return frameFacing;
    }

    public void setFrameFacing(@Nullable Direction facing) {
        this.frameFacing = facing;
        syncNow = true;
        setChanged();
    }

    public boolean isChalked() {
        return chalked;
    }

    public void setChalked(boolean value) {
        this.chalked = value;
        syncNow = true;
        setChanged();
    }

    public int glowColor() {
        String galaxy = linkDim != null
                ? com.chevron.mod.gate.GateNetwork.galaxyOf(linkDim)
                : com.chevron.mod.gate.GateNetwork.galaxyOf(level == null ? Level.OVERWORLD
                        : (level instanceof ServerLevel sl ? sl.dimension() : Level.OVERWORLD));
        return switch (galaxy) {
            case com.chevron.mod.gate.GateNetwork.PEGASUS -> 0x66FFEE;
            case com.chevron.mod.gate.GateNetwork.ORI -> 0xFFAA44;
            case com.chevron.mod.gate.GateNetwork.UNIVERSE -> 0xFFCC66;
            default -> 0x55CCFF;
        };
    }

    public GateState getState() {
        return state;
    }

    public int getDialTicks() {
        return dialTicks;
    }

    public int getLockedChevrons() {
        return lockedChevrons;
    }

    public int getKawooshTicks() {
        return kawooshTicks;
    }

    public int getActiveTicks() {
        return activeTicks;
    }

    public int[] getDialSymbols() {
        return dialSymbols.clone();
    }

    public boolean isIncoming() {
        return incoming;
    }

    @Nullable
    public BlockPos getLinkPos() {
        return linkPos;
    }

    @Nullable
    public ResourceKey<Level> getLinkDim() {
        return linkDim;
    }

    public boolean isIrisClosed() {
        return irisClosed;
    }

    public boolean isDialing() {
        return state == GateState.DIALING;
    }

    /** True when travel back through this wormhole is blocked (one-way trip). */
    public boolean isReturnBlocked() {
        return returnBlocked;
    }

    public int getAutoCloseTicks() {
        return autoCloseTicks;
    }

    public int getSustainCost() {
        return sustainCost;
    }

    public boolean isEnergyPayer() {
        return energyPayer;
    }

    /** Open time in ticks: configurable open time, shortened by an auto-close crystal. */
    public int getEffectiveOpenTicks() {
        int configured = Math.max(0, ChevronConfig.GATE_OPEN_SECONDS.get()) * 20;
        if (autoCloseTicks <= 0) {
            return configured;
        }
        return configured <= 0 ? autoCloseTicks : Math.min(configured, autoCloseTicks);
    }

    public boolean isLinkChunkForced() {
        return forcedLinkChunk;
    }

    public int getGateEnergy() {
        return gateEnergy;
    }

    public void setGateEnergy(int energy) {
        this.gateEnergy = Math.max(0, Math.min(ChevronConfig.GATE_CAPACITY.get(), energy));
        setChanged();
    }

    public int addGateEnergy(int energy) {
        int room = ChevronConfig.GATE_CAPACITY.get() - gateEnergy;
        int added = Math.max(0, Math.min(room, energy));
        if (added > 0) {
            gateEnergy += added;
            setChanged();
        }
        return added;
    }

    public int useGateEnergy(int energy) {
        int used = Math.max(0, Math.min(gateEnergy, energy));
        if (used > 0) {
            gateEnergy -= used;
            setChanged();
        }
        return used;
    }

    /** True when this gate is the large supergate block. */
    public boolean isSupergate() {
        return getBlockState().is(com.chevron.mod.registry.ModBlocks.SUPERGATE.get());
    }

    public int getSlowCloseTicks() {
        return slowCloseTicks;
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        try {
            state = GateState.valueOf(tag.getString("GateState"));
        } catch (IllegalArgumentException ex) {
            state = GateState.IDLE;
        }
        dialTicks = tag.getInt("DialTicks");
        lockedChevrons = tag.getInt("LockedChevrons");
        kawooshTicks = tag.getInt("KawooshTicks");
        activeTicks = tag.getInt("ActiveTicks");
        dialSymbols = tag.getIntArray("DialSymbols");
        irisTier = tag.contains("IrisTier") ? tag.getInt("IrisTier") : 1;
        irisOpenness = tag.contains("IrisOpenness") ? tag.getInt("IrisOpenness") : (tag.getBoolean("IrisClosed") ? 0 : 15);
        irisOpenness = Math.max(0, Math.min(15, irisOpenness));
        irisClosed = irisOpenness < com.chevron.mod.ChevronConfig.IRIS_OPEN_THRESHOLD.get();
        irisHeat = tag.getInt("IrisHeat");
        shieldActive = tag.getBoolean("ShieldActive");
        irisCode = tag.contains("IrisCode") ? tag.getString("IrisCode") : "SGC-1";
        lastRedstoneSignal = tag.getInt("LastRedstoneSignal");
        chalked = tag.getBoolean("Chalked");
        frameFacing = tag.contains("FrameFacing") ? Direction.byName(tag.getString("FrameFacing")) : null;
        incoming = tag.getBoolean("Incoming");
        warned = tag.getBoolean("Warned");
        forcedLinkChunk = tag.getBoolean("ForcedLinkChunk");
        rippleTicks = tag.getInt("RippleTicks");
        gateEnergy = tag.getInt("GateEnergy");
        autoCloseTicks = tag.getInt("AutoCloseTicks");
        sustainCost = tag.getInt("SustainCost");
        energyPayer = tag.getBoolean("EnergyPayer");
        returnBlocked = tag.getBoolean("ReturnBlocked");
        outgoingOneWay = tag.getBoolean("OutgoingOneWay");
        slowCloseTicks = tag.contains("SlowCloseTicks") ? tag.getInt("SlowCloseTicks") : -1;
        if (tag.contains("LinkPos")) {
            linkPos = BlockPos.of(tag.getLong("LinkPos"));
        } else {
            linkPos = null;
        }
        if (tag.contains("LinkDim")) {
            ResourceLocation dimId = ResourceLocation.tryParse(tag.getString("LinkDim"));
            linkDim = dimId == null ? null : ResourceKey.create(Registries.DIMENSION, dimId);
        } else {
            linkDim = null;
        }
        if (dialSymbols == null) {
            dialSymbols = new int[0];
        }
        if (state == GateState.DIALING && !incoming && (linkPos == null || linkDim == null
                || dialSymbols.length < 7 || dialSymbols.length > 9)) {
            state = GateState.IDLE;
            dialTicks = 0;
            lockedChevrons = 0;
        }
        if ((state == GateState.OPENING || state == GateState.ACTIVE) && (linkPos == null || linkDim == null)) {
            state = GateState.IDLE;
        }
        if (dialSymbols.length > 9) {
            dialSymbols = Arrays.copyOf(dialSymbols, 9);
        }
        if ((state == GateState.OPENING || state == GateState.ACTIVE) && forcedLinkChunk) {
            setLinkChunkForced(true);
        } else if (forcedLinkChunk) {
            setLinkChunkForced(false);
            forcedLinkChunk = false;
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putString("GateState", state.name());
        tag.putInt("DialTicks", dialTicks);
        tag.putInt("LockedChevrons", lockedChevrons);
        tag.putInt("KawooshTicks", kawooshTicks);
        tag.putInt("ActiveTicks", activeTicks);
        tag.putIntArray("DialSymbols", dialSymbols);
        tag.putBoolean("IrisClosed", irisClosed);
        tag.putInt("IrisTier", irisTier);
        tag.putInt("IrisOpenness", irisOpenness);
        tag.putInt("IrisHeat", irisHeat);
        tag.putBoolean("ShieldActive", shieldActive);
        tag.putString("IrisCode", irisCode);
        tag.putInt("LastRedstoneSignal", lastRedstoneSignal);
        tag.putBoolean("Chalked", chalked);
        if (frameFacing != null) {
            tag.putString("FrameFacing", frameFacing.getName());
        }
        tag.putBoolean("Incoming", incoming);
        tag.putBoolean("Warned", warned);
        tag.putBoolean("ForcedLinkChunk", forcedLinkChunk);
        tag.putInt("RippleTicks", rippleTicks);
        tag.putInt("GateEnergy", gateEnergy);
        tag.putInt("AutoCloseTicks", autoCloseTicks);
        tag.putInt("SustainCost", sustainCost);
        tag.putBoolean("EnergyPayer", energyPayer);
        tag.putBoolean("ReturnBlocked", returnBlocked);
        tag.putBoolean("OutgoingOneWay", outgoingOneWay);
        tag.putInt("SlowCloseTicks", slowCloseTicks);
        if (linkPos != null) {
            tag.putLong("LinkPos", linkPos.asLong());
        }
        if (linkDim != null) {
            tag.putString("LinkDim", linkDim.location().toString());
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        saveAdditional(tag, registries);
        return tag;
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

}
