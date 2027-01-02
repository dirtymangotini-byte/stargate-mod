package com.chevron.mod.block.entity;

import com.chevron.mod.ChevronConfig;
import com.chevron.mod.gate.GateSavedData;
import com.chevron.mod.item.CrystalUpgradeItem;
import com.chevron.mod.registry.ModBlockEntities;
import com.chevron.mod.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * DHD block entity: four upgrade crystal slots, one fuel slot, an FE buffer and the tick
 * loop that burns fuel and feeds FE into the linked Stargate. Sneak-use opens the inventory.
 */
public final class DhdBlockEntity extends BlockEntity {
    public static final int SLOT_RANGE = 0;
    public static final int SLOT_EFFICIENCY = 1;
    public static final int SLOT_EXTENDED = 2;
    public static final int SLOT_AUTO_CLOSE = 3;
    public static final int SLOT_FUEL = 4;
    public static final int SLOT_COUNT = 5;

    private final SimpleContainer container = new SimpleContainer(SLOT_COUNT) {
        @Override
        public boolean canPlaceItem(int slot, ItemStack stack) {
            if (slot == SLOT_FUEL) {
                return fuelValue(stack) > 0;
            }
            if (slot >= 0 && slot < 4) {
                return stack.getItem() instanceof CrystalUpgradeItem crystal
                        && crystal.kind().ordinal() == slot;
            }
            return false;
        }

        @Override
        public void setChanged() {
            super.setChanged();
            DhdBlockEntity.this.setChanged();
        }
    };
    private int energy;

    public DhdBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.DHD.get(), pos, state);
    }

    public SimpleContainer getContainer() {
        return container;
    }

    public static int fuelValue(ItemStack stack) {
        if (stack.isEmpty()) {
            return 0;
        }
        if (stack.is(ModItems.NAQUADAH_INGOT.get())) {
            return 2_000;
        }
        if (stack.is(ModItems.REFINED_NAQUADAH.get())) {
            return 8_000;
        }
        if (stack.is(ModItems.NAQUADRIA_INGOT.get())) {
            return 16_000;
        }
        if (stack.is(ModItems.NAQUADAH_BLOCK.get())) {
            return 18_000;
        }
        return 0;
    }

    public boolean hasCrystal(int slot) {
        ItemStack stack = container.getItem(slot);
        return stack.getItem() instanceof CrystalUpgradeItem crystal
                && crystal.kind().ordinal() == slot;
    }

    public boolean hasEfficiencyCrystal() {
        return hasCrystal(SLOT_EFFICIENCY);
    }

    public boolean hasExtendedCrystal() {
        return hasCrystal(SLOT_EXTENDED);
    }

    public boolean hasRangeCrystal() {
        return hasCrystal(SLOT_RANGE);
    }

    public boolean hasAutoCloseCrystal() {
        return hasCrystal(SLOT_AUTO_CLOSE);
    }

    /** Link range in blocks: base range, or the range crystal value. A Puddle Jumper DHD uses its larger range. */
    public int linkRange() {
        if (getBlockState().is(com.chevron.mod.registry.ModBlocks.PUDDLE_JUMPER_DHD.get())) {
            return ChevronConfig.PJ_DHD_RANGE.get();
        }
        return hasRangeCrystal() ? ChevronConfig.DHD_RANGE_CRYSTAL.get() : ChevronConfig.DHD_BASE_RANGE.get();
    }

    public int getDhdEnergy() {
        return energy;
    }

    public void setDhdEnergy(int value) {
        this.energy = Math.max(0, Math.min(ChevronConfig.DHD_CAPACITY.get(), value));
        setChanged();
    }

    public int addBufferEnergy(int amount) {
        int room = ChevronConfig.DHD_CAPACITY.get() - energy;
        int added = Math.max(0, Math.min(room, amount));
        if (added > 0) {
            energy += added;
            setChanged();
        }
        return added;
    }

    public int useBufferEnergy(int amount) {
        int used = Math.max(0, Math.min(energy, amount));
        if (used > 0) {
            energy -= used;
            setChanged();
        }
        return used;
    }

    public static void tick(Level level, BlockPos pos, BlockState state, DhdBlockEntity dhd) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        int cap = ChevronConfig.DHD_CAPACITY.get();
        if (dhd.energy < cap) {
            ItemStack fuel = dhd.container.getItem(SLOT_FUEL);
            int value = fuelValue(fuel);
            if (value > 0) {
                fuel.shrink(1);
                dhd.addBufferEnergy(value);
                dhd.container.setChanged();
            }
        }
        if (dhd.energy <= 0) {
            return;
        }
        BlockPos gatePos = linkedGate(serverLevel, pos, dhd.linkRange());
        if (gatePos == null || !(serverLevel.getBlockEntity(gatePos) instanceof StargateBlockEntity gate)) {
            return;
        }
        int rate = ChevronConfig.DHD_TRANSFER_PER_TICK.get();
        if (dhd.hasEfficiencyCrystal()) {
            rate *= 2;
        }
        int moved = gate.addGateEnergy(Math.min(rate, dhd.energy));
        if (moved > 0) {
            dhd.useBufferEnergy(moved);
        }
    }

    /** Nearest registered gate within range, or null. */
    public static BlockPos linkedGate(ServerLevel level, BlockPos dhdPos, int range) {
        BlockPos best = null;
        double bestDist = (double) range * range;
        GateSavedData saved = GateSavedData.get(level);
        for (BlockPos pos : saved.positions(level)) {
            if (!(level.getBlockEntity(pos) instanceof StargateBlockEntity)) {
                continue;
            }
            double dist = pos.distSqr(dhdPos);
            if (dist <= bestDist) {
                bestDist = dist;
                best = pos;
            }
        }
        return best;
    }

    /** Nearest linked DHD for a gate, or null. */
    public static DhdBlockEntity findDhdForGate(ServerLevel level, BlockPos gatePos) {
        DhdBlockEntity best = null;
        double bestDist = Double.MAX_VALUE;
        int r = Math.max(ChevronConfig.DHD_BASE_RANGE.get(), ChevronConfig.DHD_RANGE_CRYSTAL.get());
        for (BlockPos p : BlockPos.betweenClosed(gatePos.offset(-r, -4, -r), gatePos.offset(r, 6, r))) {
            if (level.getBlockEntity(p) instanceof DhdBlockEntity dhd) {
                double dist = p.distSqr(gatePos);
                if (dist <= (double) dhd.linkRange() * dhd.linkRange() && dist < bestDist) {
                    bestDist = dist;
                    best = dhd;
                }
            }
        }
        return best;
    }

    public static int autoCloseTicksNear(ServerLevel level, BlockPos gatePos) {
        DhdBlockEntity dhd = findDhdForGate(level, gatePos);
        if (dhd != null && dhd.hasAutoCloseCrystal()) {
            return Math.max(1, ChevronConfig.DHD_AUTO_CLOSE_SECONDS.get()) * 20;
        }
        return 0;
    }

    public static boolean hasExtendedCrystalNear(ServerLevel level, BlockPos gatePos) {
        DhdBlockEntity dhd = findDhdForGate(level, gatePos);
        return dhd != null && dhd.hasExtendedCrystal();
    }

    /** Dial range for a DHD or Puddle Jumper DHD at a position. */
    public static int dialRangeAt(ServerLevel level, BlockPos pos) {
        if (level.getBlockState(pos).is(com.chevron.mod.registry.ModBlocks.PUDDLE_JUMPER_DHD.get())) {
            return ChevronConfig.PJ_DHD_RANGE.get();
        }
        return rangeAt(level, pos);
    }

    /** Link range for a DHD block position, used when no block entity is loaded yet. */
    public static int rangeAt(ServerLevel level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof DhdBlockEntity dhd
                ? dhd.linkRange() : ChevronConfig.DHD_BASE_RANGE.get();
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        energy = tag.getInt("DhdEnergy");
        if (tag.contains("Items")) {
            container.fromTag(tag.getList("Items", 10), registries);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("DhdEnergy", energy);
        tag.put("Items", container.createTag(registries));
    }

    /** Drops the inventory contents into the world. */
    public void dropContents(ServerLevel level, BlockPos pos) {
        for (int i = 0; i < container.getContainerSize(); i++) {
            ItemStack stack = container.getItem(i);
            if (!stack.isEmpty()) {
                net.minecraft.world.Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5,
                        pos.getZ() + 0.5, stack.copy());
                container.setItem(i, ItemStack.EMPTY);
            }
        }
    }
}
