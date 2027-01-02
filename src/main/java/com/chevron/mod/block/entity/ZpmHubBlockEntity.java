package com.chevron.mod.block.entity;

import com.chevron.mod.compat.ZpmCharging;
import com.chevron.mod.item.ZpmItem;
import com.chevron.mod.registry.ModBlockEntities;
import com.chevron.mod.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * ZPM Hub. Holds up to six ZPMs, shares charge evenly between them each second,
 * and lets nearby gates draw FE-equivalent energy from the stored charge.
 */
public final class ZpmHubBlockEntity extends BlockEntity {
    public static final int MAX_ZPMS = 6;
    private final List<ItemStack> zpms = new ArrayList<>();

    public ZpmHubBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ZPM_HUB.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, ZpmHubBlockEntity hub) {
        if (level.isClientSide) {
            return;
        }
        if (level.getGameTime() % 20 == 0) {
            if (hub.shareCharge()) {
                hub.setChanged();
            }
        }
    }

    public boolean addZpm(ItemStack stack) {
        if (stack.isEmpty() || !stack.is(ModItems.ZPM.get()) || zpms.size() >= MAX_ZPMS) {
            return false;
        }
        zpms.add(stack.copyWithCount(1));
        shareCharge();
        setChanged();
        return true;
    }

    @Nullable
    public ItemStack removeZpm() {
        if (zpms.isEmpty()) {
            return null;
        }
        ItemStack out = zpms.remove(zpms.size() - 1);
        setChanged();
        return out;
    }

    public List<ItemStack> zpms() {
        return zpms;
    }

    public int totalCharge() {
        int sum = 0;
        for (ItemStack stack : zpms) {
            if (stack.is(ModItems.ZPM.get())) {
                sum += ZpmItem.getCharge(stack);
            }
        }
        return sum;
    }

    public int availableFe() {
        return totalCharge() * ZpmCharging.fePerChargeUnit();
    }

    /** Shares charge evenly across all stored ZPMs. Returns true when any charge moved. */
    public boolean shareCharge() {
        if (zpms.size() <= 1) {
            return false;
        }
        int total = totalCharge();
        int each = total / zpms.size();
        int extra = total % zpms.size();
        boolean moved = false;
        for (int i = 0; i < zpms.size(); i++) {
            ItemStack stack = zpms.get(i);
            int want = each + (i < extra ? 1 : 0);
            int have = ZpmItem.getCharge(stack);
            if (have != want) {
                stack.setDamageValue(ZpmItem.MAX_CHARGE - want);
                moved = true;
            }
        }
        return moved;
    }

    /** Draws FE from the stored ZPM charge. Charge is spent in 0.1% steps. Returns FE spent. */
    public int drawFe(int fe) {
        if (fe <= 0) {
            return 0;
        }
        int perUnit = ZpmCharging.fePerChargeUnit();
        int units = (fe + perUnit - 1) / perUnit;
        int spent = 0;
        for (ItemStack stack : zpms) {
            if (spent >= units) {
                break;
            }
            if (!stack.is(ModItems.ZPM.get())) {
                continue;
            }
            int have = ZpmItem.getCharge(stack);
            int take = Math.min(have, units - spent);
            if (take > 0) {
                stack.setDamageValue(Math.min(ZpmItem.MAX_CHARGE, stack.getDamageValue() + take));
                spent += take;
            }
        }
        if (spent > 0) {
            setChanged();
        }
        return spent * perUnit;
    }

    /** True when the hub can pay this FE amount. */
    public boolean canPay(int fe) {
        return availableFe() >= fe;
    }

    /** Finds the nearest ZPM Hub within range of a point. */
    @Nullable
    public static ZpmHubBlockEntity nearest(ServerLevel level, BlockPos around, int range) {
        ZpmHubBlockEntity best = null;
        double bestDist = Double.MAX_VALUE;
        for (BlockPos pos : BlockPos.betweenClosed(around.offset(-range, -range, -range),
                around.offset(range, range, range))) {
            if (level.getBlockEntity(pos) instanceof ZpmHubBlockEntity hub) {
                double d = pos.distSqr(around);
                if (d < bestDist) {
                    bestDist = d;
                    best = hub;
                }
            }
        }
        return best;
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        zpms.clear();
        ListTag list = tag.getList("Zpms", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size() && zpms.size() < MAX_ZPMS; i++) {
            ItemStack stack = ItemStack.parseOptional(registries, list.getCompound(i));
            if (!stack.isEmpty()) {
                zpms.add(stack);
            }
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ListTag list = new ListTag();
        for (ItemStack stack : zpms) {
            CompoundTag item = new CompoundTag();
            stack.save(registries, item);
            list.add(item);
        }
        tag.put("Zpms", list);
    }
}
