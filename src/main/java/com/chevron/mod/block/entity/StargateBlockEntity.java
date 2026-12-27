package com.chevron.mod.block.entity;

import com.chevron.mod.block.StargateBlock;
import com.chevron.mod.gate.Abydos;
import com.chevron.mod.gate.Celestis;
import com.chevron.mod.gate.Chulak;
import com.chevron.mod.gate.Destiny;
import com.chevron.mod.gate.Cimmeria;
import com.chevron.mod.gate.Dakara;
import com.chevron.mod.gate.GateAddress;
import com.chevron.mod.gate.GateAddresses;
import com.chevron.mod.gate.GateSavedData;
import com.chevron.mod.gate.GateState;
import com.chevron.mod.gate.GateTravel;
import com.chevron.mod.gate.Langara;
import com.chevron.mod.gate.Lantea;
import com.chevron.mod.gate.Othala;
import com.chevron.mod.registry.ModBlockEntities;
import com.chevron.mod.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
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
    private static final int OPEN_TICKS = 600;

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
    private boolean syncNow = true;

    public StargateBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.STARGATE.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, StargateBlockEntity gate) {
        if (level.isClientSide) {
            return;
        }
        switch (gate.state) {
            case IDLE -> {
                // Nothing to tick.
            }
            case DIALING -> gate.tickDialing();
            case OPENING -> gate.tickOpening();
            case ACTIVE -> gate.tickActive();
        }
        if (!level.isClientSide) {
            boolean animating = gate.state == GateState.DIALING && gate.dialTicks % 2 == 0;
            if (gate.syncNow || animating) {
                gate.syncNow = false;
                gate.setChanged();
                level.sendBlockUpdated(pos, state, state, Block.UPDATE_CLIENTS);
            }
        }
    }

    private void tickDialing() {
        dialTicks++;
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

    private void tickOpening() {
        kawooshTicks++;
        if (kawooshTicks >= KAWOOSH_TICKS) {
            state = GateState.ACTIVE;
            activeTicks = 0;
            syncNow = true;
        }
    }

    private void tickActive() {
        activeTicks++;
        GateTravel.tick(this);
        if (activeTicks >= OPEN_TICKS) {
            close(true, true);
        }
    }

    /**
     * Starts a dial sequence. Returns null on success, or a translation key for the failure.
     */
    @Nullable
    public String startDial(GateAddress address, int[] symbols) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return "message.chevron.no_gate_nearby";
        }
        if (!GateAddresses.validSymbols(symbols) || !address.matches(symbols)) {
            return symbols != null && symbols.length == 9
                    ? "message.chevron.invalid_nine_chevron" : "message.chevron.invalid_address";
        }
        if (state != GateState.IDLE) {
            return "message.chevron.gate_busy";
        }
        if (address.dimension().equals(serverLevel.dimension())) {
            return "message.chevron.same_world";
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
        } else {
            targetPos = GateSavedData.get(serverLevel).find(targetLevel);
        }
        if (targetPos == null || !(targetLevel.getBlockEntity(targetPos) instanceof StargateBlockEntity other)) {
            return "message.chevron.no_target_gate";
        }
        if (other.state != GateState.IDLE) {
            return "message.chevron.destination_busy";
        }

        this.state = GateState.DIALING;
        this.dialTicks = 0;
        this.lockedChevrons = 0;
        this.kawooshTicks = 0;
        this.activeTicks = 0;
        this.dialSymbols = symbols.clone();
        this.linkPos = targetPos.immutable();
        this.linkDim = address.dimension();
        setLit(false);
        playSound(ModSounds.GATE_DIAL.get(), 1.0F, 1.0F);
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
        this.kawooshTicks = 0;
        this.lockedChevrons = dialSymbols.length;
        this.activeTicks = 0;
        setLit(true);
        playSound(ModSounds.GATE_OPEN.get(), 1.4F, 1.0F);
        other.beginIncoming(worldPosition.immutable(), serverLevel.dimension(), dialSymbols.length);
        syncNow = true;
    }

    private void beginIncoming(BlockPos origin, ResourceKey<Level> originDim, int chevrons) {
        this.state = GateState.OPENING;
        this.kawooshTicks = 0;
        this.activeTicks = 0;
        this.dialTicks = 0;
        this.lockedChevrons = Math.max(chevrons, 7);
        this.dialSymbols = new int[0];
        this.linkPos = origin;
        this.linkDim = originDim;
        setLit(true);
        playSound(ModSounds.GATE_OPEN.get(), 1.4F, 1.0F);
        syncNow = true;
        setChanged();
    }

    public void close(boolean notifyPartner, boolean playCloseSound) {
        if (state == GateState.IDLE) {
            return;
        }
        BlockPos partnerPos = linkPos;
        ResourceKey<Level> partnerDim = linkDim;
        boolean wasOpen = state == GateState.OPENING || state == GateState.ACTIVE;
        resetToIdle();
        if (playCloseSound) {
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
    }

    private void resetToIdle() {
        this.state = GateState.IDLE;
        this.dialTicks = 0;
        this.lockedChevrons = 0;
        this.kawooshTicks = 0;
        this.activeTicks = 0;
        this.dialSymbols = new int[0];
        this.linkPos = null;
        this.linkDim = null;
        setLit(false);
        syncNow = true;
        setChanged();
    }

    public void onGateBroken() {
        close(true, false);
    }

    public void toggleIris() {
        irisClosed = !irisClosed;
        syncNow = true;
        setChanged();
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
            level.playSound(null, worldPosition, sound, SoundSource.BLOCKS, volume, pitch);
        }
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
        irisClosed = tag.getBoolean("IrisClosed");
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
        if (state == GateState.DIALING && (linkPos == null || linkDim == null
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
