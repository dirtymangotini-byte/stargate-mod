package com.chevron.mod.block.entity;

import com.chevron.mod.block.TransportRingsBlock;
import com.chevron.mod.compat.ChevronEnergy;
import com.chevron.mod.compat.ChevronEnergyStorage;
import com.chevron.mod.registry.ModBlockEntities;
import com.chevron.mod.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Transport rings controller: pairing links with a limit and access list, optional
 * dimensional module for cross-dimension links, glyph-address dialing mode and a short
 * charge before moving every entity on the platform to the target ring.
 */
public final class TransportRingsBlockEntity extends BlockEntity {
    public static final int CHARGE_TICKS = 40;
    private static final int LINK_RANGE = 64;
    private int progress = -1;
    @Nullable
    private BlockPos target;
    @Nullable
    private String targetDim;
    private final ChevronEnergyStorage energy = new ChevronEnergyStorage(com.chevron.mod.ChevronConfig.RINGS_CAPACITY.get(), 0, 0);
    private final List<String> links = new ArrayList<>();
    private final List<String> guests = new ArrayList<>();
    private String owner = "";
    private boolean dimensional;

    public TransportRingsBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.TRANSPORT_RINGS.get(), pos, state);
    }

    public boolean isActive() {
        return progress >= 0;
    }

    public ChevronEnergyStorage getEnergyStorage() {
        return energy;
    }

    public TransportRingsBlock.RingStyle style() {
        return getBlockState().getBlock() instanceof TransportRingsBlock block
                ? block.style() : TransportRingsBlock.RingStyle.GOAULD;
    }

    public String getOwnerName() {
        return owner;
    }

    public void setOwner(String name) {
        owner = name == null ? "" : name;
        setChanged();
    }

    public boolean hasDimensionalModule() {
        return dimensional;
    }

    public void setDimensionalModule(boolean installed) {
        dimensional = installed;
        setChanged();
    }

    public int linkLimit() {
        return com.chevron.mod.ChevronConfig.RINGS_LINK_LIMIT.get();
    }

    public List<String> links() {
        return List.copyOf(links);
    }

    public List<String> guests() {
        return List.copyOf(guests);
    }

    public boolean canControl(Player player) {
        if (player == null) {
            return false;
        }
        if (owner.isBlank()) {
            return true;
        }
        return owner.equalsIgnoreCase(player.getGameProfile().getName()) || player.hasPermissions(2);
    }

    /** The access list applies when guests are listed: owner, guests and operators may use it. Empty list is public. */
    public boolean canUse(Player player) {
        if (guests.isEmpty()) {
            return true;
        }
        if (player == null) {
            return false;
        }
        if (player.hasPermissions(2)) {
            return true;
        }
        String name = player.getGameProfile().getName();
        if (!owner.isBlank() && owner.equalsIgnoreCase(name)) {
            return true;
        }
        for (String guest : guests) {
            if (guest.equalsIgnoreCase(name)) {
                return true;
            }
        }
        return false;
    }

    public boolean addGuest(String name) {
        if (name == null || name.isBlank()) {
            return false;
        }
        String clean = name.trim();
        for (String guest : guests) {
            if (guest.equalsIgnoreCase(clean)) {
                return false;
            }
        }
        guests.add(clean);
        setChanged();
        return true;
    }

    public boolean removeGuest(String name) {
        if (name == null) {
            return false;
        }
        boolean removed = guests.removeIf(guest -> guest.equalsIgnoreCase(name.trim()));
        if (removed) {
            setChanged();
        }
        return removed;
    }

    /** Glyph address for this ring, derived from its dimension and position. */
    public String ringAddress() {
        ResourceLocation dim = level == null ? ResourceLocation.parse("minecraft:overworld")
                : level.dimension().location();
        return addressFor(dim, worldPosition);
    }

    public static String addressFor(ResourceLocation dimension, BlockPos pos) {
        int hash = dimension.toString().hashCode();
        hash = hash * 31 + pos.getX() * 73856093 ^ pos.getY() * 19349663 ^ pos.getZ() * 83492791;
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < 6; i++) {
            out.append((char) ('A' + Math.floorMod(hash >> (i * 4), 26)));
        }
        return out.substring(0, 3) + "-" + out.substring(3);
    }

    public boolean isLinkedTo(BlockPos pos) {
        for (String entry : links) {
            ParsedLink link = parseLink(entry);
            if (link != null && sameDim(link.dim(), currentDim()) && link.pos().equals(pos)) {
                return true;
            }
        }
        return false;
    }

    private String currentDim() {
        return level == null ? "minecraft:overworld" : level.dimension().location().toString();
    }

    public boolean linkTo(BlockPos other) {
        if (level == null || other == null || other.equals(worldPosition)) {
            return false;
        }
        if (!(level.getBlockEntity(other) instanceof TransportRingsBlockEntity targetRings)) {
            return false;
        }
        if (isLinkedTo(other)) {
            return true;
        }
        if (links.size() >= linkLimit() || targetRings.links.size() >= targetRings.linkLimit()) {
            return false;
        }
        links.add(currentDim() + "|" + other.getX() + "|" + other.getY() + "|" + other.getZ());
        setChanged();
        return true;
    }

    public boolean unlink(BlockPos other) {
        boolean removed = links.removeIf(entry -> {
            ParsedLink link = parseLink(entry);
            return link != null && link.pos().equals(other);
        });
        if (removed) {
            setChanged();
        }
        return removed;
    }

    /** Links to a ring in another dimension. Both rings must have a dimensional module installed. */
    public boolean linkAcrossDimensions(ServerLevel otherLevel, BlockPos other) {
        if (level == null || otherLevel == null || level.dimension().equals(otherLevel.dimension())) {
            return false;
        }
        if (!(otherLevel.getBlockEntity(other) instanceof TransportRingsBlockEntity otherRings)) {
            return false;
        }
        if (!dimensional || !otherRings.dimensional) {
            return false;
        }
        if (links.size() >= linkLimit() || otherRings.links.size() >= otherRings.linkLimit()) {
            return false;
        }
        links.add(otherLevel.dimension().location() + "|" + other.getX() + "|" + other.getY() + "|" + other.getZ());
        setChanged();
        return true;
    }

    public boolean toggleLink(ServerLevel serverLevel, BlockPos other) {
        if (isLinkedTo(other)) {
            return unlink(other);
        }
        return linkTo(other);
    }

    private record ParsedLink(String dim, BlockPos pos) {
    }

    @Nullable
    private static ParsedLink parseLink(String entry) {
        String[] parts = entry.split("\\|");
        if (parts.length != 4) {
            return null;
        }
        try {
            return new ParsedLink(parts[0], new BlockPos(Integer.parseInt(parts[1]),
                    Integer.parseInt(parts[2]), Integer.parseInt(parts[3])));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static boolean sameDim(String a, String b) {
        return a.equals(b);
    }

    @Nullable
    private ServerLevel serverLevel() {
        return level instanceof ServerLevel server ? server : null;
    }

    public record RingTarget(ServerLevel level, BlockPos pos) {
    }

    /** Finds the linked target ring, or the nearest ring in the same dimension when no links exist. */
    @Nullable
    public RingTarget findPartner(@Nullable String glyphAddress) {
        if (level == null || level.isClientSide) {
            return null;
        }
        ServerLevel server = serverLevel();
        if (server == null) {
            return null;
        }
        boolean glyphMode = com.chevron.mod.ChevronConfig.RINGS_GLYPH_DIALING.get();
        if (glyphMode) {
            if (glyphAddress == null || glyphAddress.isBlank()) {
                return null;
            }
            for (String entry : links) {
                ParsedLink link = parseLink(entry);
                if (link == null) {
                    continue;
                }
                ServerLevel targetLevel = server.getServer().getLevel(ResourceKey.create(Registries.DIMENSION,
                        ResourceLocation.tryParse(link.dim())));
                if (targetLevel == null) {
                    continue;
                }
                if (!targetLevel.dimension().equals(server.dimension())) {
                    if (!dimensional || !hasDimensional(targetLevel, link.pos())) {
                        continue;
                    }
                }
                if (targetLevel.getBlockEntity(link.pos()) instanceof TransportRingsBlockEntity other
                        && other.ringAddress().equalsIgnoreCase(glyphAddress.trim())) {
                    return new RingTarget(targetLevel, link.pos());
                }
            }
            RingTarget near = findNearest(server, glyphAddress);
            if (near != null) {
                return near;
            }
            return null;
        }
        for (String entry : links) {
            ParsedLink link = parseLink(entry);
            if (link == null) {
                continue;
            }
            ServerLevel targetLevel = server.getServer().getLevel(ResourceKey.create(Registries.DIMENSION,
                    ResourceLocation.tryParse(link.dim())));
            if (targetLevel == null) {
                continue;
            }
            boolean crossDim = !targetLevel.dimension().equals(server.dimension());
            if (crossDim && (!dimensional || !hasDimensional(targetLevel, link.pos()))) {
                continue;
            }
            if (targetLevel.getBlockEntity(link.pos()) instanceof TransportRingsBlockEntity) {
                return new RingTarget(targetLevel, link.pos());
            }
        }
        return findNearest(server, null);
    }

    private boolean hasDimensional(ServerLevel otherLevel, BlockPos pos) {
        return otherLevel.getBlockEntity(pos) instanceof TransportRingsBlockEntity other && other.dimensional;
    }

    @Nullable
    private RingTarget findNearest(ServerLevel server, @Nullable String glyphAddress) {
        BlockPos best = null;
        double bestDistance = (double) LINK_RANGE * LINK_RANGE;
        int r = 32;
        for (BlockPos p : BlockPos.betweenClosed(worldPosition.offset(-r, -16, -r), worldPosition.offset(r, 32, r))) {
            if (p.equals(worldPosition) || !isRing(server.getBlockState(p))) {
                continue;
            }
            if (glyphAddress != null) {
                if (!(server.getBlockEntity(p) instanceof TransportRingsBlockEntity other)
                        || !other.ringAddress().equalsIgnoreCase(glyphAddress.trim())) {
                    continue;
                }
            }
            double distance = p.distSqr(worldPosition);
            if (distance < bestDistance && distance <= (double) LINK_RANGE * LINK_RANGE) {
                bestDistance = distance;
                best = p.immutable();
            }
        }
        return best == null ? null : new RingTarget(server, best);
    }

    private static boolean isRing(BlockState state) {
        return state.is(ModBlocks.TRANSPORT_RINGS.get()) || state.is(ModBlocks.ANCIENT_RINGS.get())
                || state.is(ModBlocks.GOAULD_RINGS.get());
    }

    public boolean hasPartner() {
        return findPartner(null) != null;
    }

    public boolean start() {
        return startWithAddress(null);
    }

    public boolean startWithAddress(@Nullable String address) {
        if (level == null || level.isClientSide || isActive()) {
            return false;
        }
        RingTarget found = findPartner(address);
        if (found == null) {
            return false;
        }
        target = found.pos().immutable();
        targetDim = found.level().dimension().location().toString();
        progress = 0;
        setActiveState(true);
        if (level instanceof ServerLevel serverLevel) {
            BlockState state = getBlockState();
            var sound = state.getBlock() instanceof TransportRingsBlock block
                    ? block.teleportSound() : com.chevron.mod.registry.ModSounds.RINGS_TELEPORT.get();
            serverLevel.playSound(null, worldPosition, sound, SoundSource.BLOCKS, 0.9F, 0.7F);
            serverLevel.sendParticles(ParticleTypes.PORTAL, worldPosition.getX() + 0.5, worldPosition.getY() + 1.1,
                    worldPosition.getZ() + 0.5, 24, 1.0, 0.9, 1.0, 0.08);
        }
        return true;
    }

    public static void tick(Level level, BlockPos pos, BlockState state, TransportRingsBlockEntity rings) {
        if (level.isClientSide) {
            return;
        }
        int room = rings.energy.getMaxEnergyStored() - rings.energy.getEnergyStored();
        if (room > 0) {
            int pulled = ChevronEnergy.pull(level, pos, room, false);
            if (pulled > 0) {
                rings.energy.addEnergy(pulled);
                rings.setChanged();
            }
        }
        if (rings.progress < 0) {
            return;
        }
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        rings.progress++;
        if (rings.progress < CHARGE_TICKS) {
            return;
        }
        BlockPos destination = rings.target;
        String dim = rings.targetDim;
        rings.progress = -1;
        rings.target = null;
        rings.targetDim = null;
        rings.setActiveState(false);
        if (destination == null) {
            return;
        }
        ServerLevel targetLevel = serverLevel;
        if (dim != null && !dim.equals(serverLevel.dimension().location().toString())) {
            targetLevel = serverLevel.getServer().getLevel(ResourceKey.create(Registries.DIMENSION,
                    ResourceLocation.tryParse(dim)));
        }
        if (targetLevel == null || !isRing(targetLevel.getBlockState(destination))) {
            return;
        }
        // Cross-dimension travel needs the module at the destination ring too.
        if (!targetLevel.dimension().equals(serverLevel.dimension())) {
            if (!rings.dimensional || !(targetLevel.getBlockEntity(destination) instanceof TransportRingsBlockEntity other
                    && other.dimensional)) {
                return;
            }
        }
        BlockPos landing = destination.above();
        for (int i = 0; i < 2; i++) {
            BlockPos clear = landing.above(i);
            if (targetLevel.getBlockState(clear).canBeReplaced()) {
                targetLevel.setBlock(clear, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3);
            }
        }
        AABB area = new AABB(pos.getX() - 1.5, pos.getY(), pos.getZ() - 1.5,
                pos.getX() + 2.5, pos.getY() + 3.0, pos.getZ() + 2.5);
        List<Entity> riders = serverLevel.getEntitiesOfClass(Entity.class, area, e -> !e.isSpectator() && e.isAlive());
        double tx = destination.getX() + 0.5;
        double ty = landing.getY();
        double tz = destination.getZ() + 0.5;
        for (Entity entity : riders) {
            entity.teleportTo(targetLevel, tx, ty, tz, Set.of(), entity.getYRot(), entity.getXRot());
            entity.resetFallDistance();
        }
        BlockState targetState = targetLevel.getBlockState(destination);
        var destSound = targetState.getBlock() instanceof TransportRingsBlock block
                ? block.teleportSound() : com.chevron.mod.registry.ModSounds.RINGS_TELEPORT.get();
        targetLevel.playSound(null, destination, destSound, SoundSource.BLOCKS, 1.0F, 1.15F);
        targetLevel.sendParticles(ParticleTypes.PORTAL, tx, ty + 1.0, tz, 32, 1.0, 1.0, 1.0, 0.1);
        targetLevel.sendParticles(ParticleTypes.REVERSE_PORTAL, tx, ty + 1.0, tz, 20, 1.0, 1.0, 1.0, 0.08);
    }

    /** Pairing screen state: first line meta, then one line per nearby ring. */
    public String stateData() {
        StringBuilder out = new StringBuilder();
        out.append(owner).append('|').append(style().name().toLowerCase()).append('|')
                .append(ringAddress()).append('|').append(dimensional).append('|').append(linkLimit())
                .append('|').append(String.join(",", guests));
        if (level == null) {
            return out.toString();
        }
        int count = 0;
        for (int dx = -16; dx <= 16 && count < 6; dx++) {
            for (int dy = -6; dy <= 6 && count < 6; dy++) {
                for (int dz = -16; dz <= 16 && count < 6; dz++) {
                    BlockPos p = worldPosition.offset(dx, dy, dz);
                    if (p.equals(worldPosition) || !isRing(level.getBlockState(p))) {
                        continue;
                    }
                    if (level.getBlockEntity(p) instanceof TransportRingsBlockEntity other) {
                        out.append('\n').append(p.getX()).append('|').append(p.getY()).append('|').append(p.getZ())
                                .append('|').append(isLinkedTo(p)).append('|')
                                .append(other.style().name().toLowerCase()).append('|').append(other.ringAddress());
                        count++;
                    }
                }
            }
        }
        return out.toString();
    }

    /** Applies a pairing screen action. Returns true when the action changed something. */
    public boolean applyAction(Player player, int action, String value) {
        if (!canControl(player)) {
            return false;
        }
        if (action == 1 && level instanceof ServerLevel server) {
            String[] parts = value.split(",");
            if (parts.length != 3) {
                return false;
            }
            try {
                BlockPos other = new BlockPos(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]),
                        Integer.parseInt(parts[2]));
                if (isLinkedTo(other)) {
                    return unlink(other);
                }
                return linkTo(other);
            } catch (NumberFormatException e) {
                return false;
            }
        }
        if (action == 2) {
            return addGuest(value);
        }
        if (action == 3) {
            return removeGuest(value);
        }
        return false;
    }

    private void setActiveState(boolean active) {
        if (level == null) {
            return;
        }
        BlockState state = getBlockState();
        if (state.hasProperty(TransportRingsBlock.ACTIVE) && state.getValue(TransportRingsBlock.ACTIVE) != active) {
            level.setBlock(worldPosition, state.setValue(TransportRingsBlock.ACTIVE, active), 3);
        }
        setChanged();
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        progress = tag.getInt("Progress");
        target = tag.contains("TargetX") ? new BlockPos(tag.getInt("TargetX"), tag.getInt("TargetY"), tag.getInt("TargetZ")) : null;
        targetDim = tag.contains("TargetDim") ? tag.getString("TargetDim") : null;
        energy.setEnergy(tag.getInt("Energy"));
        owner = tag.getString("Owner");
        dimensional = tag.getBoolean("Dimensional");
        links.clear();
        ListTag linkList = tag.getList("Links", 8);
        for (int i = 0; i < linkList.size(); i++) {
            links.add(linkList.getString(i));
        }
        guests.clear();
        ListTag guestList = tag.getList("Guests", 8);
        for (int i = 0; i < guestList.size(); i++) {
            guests.add(guestList.getString(i));
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Progress", progress);
        tag.putInt("Energy", energy.getEnergyStored());
        if (target != null) {
            tag.putInt("TargetX", target.getX());
            tag.putInt("TargetY", target.getY());
            tag.putInt("TargetZ", target.getZ());
        }
        if (targetDim != null) {
            tag.putString("TargetDim", targetDim);
        }
        tag.putString("Owner", owner);
        tag.putBoolean("Dimensional", dimensional);
        ListTag linkList = new ListTag();
        for (String link : links) {
            linkList.add(StringTag.valueOf(link));
        }
        tag.put("Links", linkList);
        ListTag guestList = new ListTag();
        for (String guest : guests) {
            guestList.add(StringTag.valueOf(guest));
        }
        tag.put("Guests", guestList);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
