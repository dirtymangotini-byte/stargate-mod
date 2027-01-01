package com.chevron.mod.compat;

import com.chevron.mod.Chevron;
import com.chevron.mod.item.ZpmItem;
import com.chevron.mod.registry.ModItems;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.energy.IEnergyStorage;

/**
 * Registers an FE item capability for the ZPM so FE cables, batteries and chargers from
 * any mod can fill it. Partial FE is stored in the ZPM item until it makes a 0.1% charge.
 */
@EventBusSubscriber(modid = Chevron.MOD_ID)
public final class PowerCapabilities {
    private static final String BUFFER_TAG = "FeBuffer";

    private PowerCapabilities() {
    }

    @SubscribeEvent
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerItem(Capabilities.EnergyStorage.ITEM,
                (stack, context) -> new ZpmEnergyStorage(stack), ModItems.ZPM.get());
    }

    public static final class ZpmEnergyStorage implements IEnergyStorage {
        private final ItemStack stack;

        public ZpmEnergyStorage(ItemStack stack) {
            this.stack = stack;
        }

        private int getBuffer() {
            return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getInt(BUFFER_TAG);
        }

        private void setBuffer(int value) {
            CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
            if (value <= 0) {
                tag.remove(BUFFER_TAG);
            } else {
                tag.putInt(BUFFER_TAG, value);
            }
            stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        }

        private int getStoredEver() {
            return ZpmItem.getCharge(stack) * ZpmCharging.fePerChargeUnit() + getBuffer();
        }

        @Override
        public int receiveEnergy(int toReceive, boolean simulate) {
            if (toReceive <= 0 || ZpmItem.getCharge(stack) >= ZpmItem.MAX_CHARGE) {
                return 0;
            }
            int capacity = ZpmItem.MAX_CHARGE * ZpmCharging.fePerChargeUnit();
            int accepted = Math.min(toReceive, capacity - getStoredEver());
            if (accepted <= 0) {
                return 0;
            }
            if (!simulate) {
                int perUnit = ZpmCharging.fePerChargeUnit();
                int buffer = getBuffer() + accepted;
                int units = Math.min(buffer / perUnit, ZpmItem.MAX_CHARGE - ZpmItem.getCharge(stack));
                if (units > 0) {
                    ZpmItem.addCharge(stack, units);
                    buffer -= units * perUnit;
                }
                if (ZpmItem.getCharge(stack) >= ZpmItem.MAX_CHARGE) {
                    buffer = 0;
                }
                setBuffer(buffer);
            }
            return accepted;
        }

        @Override
        public int extractEnergy(int toExtract, boolean simulate) {
            return 0;
        }

        @Override
        public int getEnergyStored() {
            return getStoredEver();
        }

        @Override
        public int getMaxEnergyStored() {
            return ZpmItem.MAX_CHARGE * ZpmCharging.fePerChargeUnit();
        }

        @Override
        public boolean canExtract() {
            return false;
        }

        @Override
        public boolean canReceive() {
            return ZpmItem.getCharge(stack) < ZpmItem.MAX_CHARGE;
        }
    }
}
