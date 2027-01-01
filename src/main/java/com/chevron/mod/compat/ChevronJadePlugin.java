package com.chevron.mod.compat;

import com.chevron.mod.Chevron;
import com.chevron.mod.block.DialingComputerBlock;
import com.chevron.mod.block.NaquadahGeneratorBlock;
import com.chevron.mod.block.PowerRelayBlock;
import com.chevron.mod.block.ReactorControllerBlock;
import com.chevron.mod.block.entity.DialingComputerBlockEntity;
import com.chevron.mod.block.entity.NaquadahGeneratorBlockEntity;
import com.chevron.mod.block.entity.PowerRelayBlockEntity;
import com.chevron.mod.block.entity.ReactorControllerBlockEntity;
import com.chevron.mod.entity.ShipEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.EntityAccessor;
import snownee.jade.api.IComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;
import snownee.jade.api.config.IPluginConfig;

/**
 * Optional Jade plugin. Shows Chevron FE buffers on machines and ship hull/cargo
 * when Jade is installed. Jade is not required.
 */
@WailaPlugin(Chevron.MOD_ID)
public final class ChevronJadePlugin implements IWailaPlugin {
    private static final ResourceLocation FE_UID = ResourceLocation.fromNamespaceAndPath(Chevron.MOD_ID, "fe_buffer");
    private static final ResourceLocation SHIP_UID = ResourceLocation.fromNamespaceAndPath(Chevron.MOD_ID, "ship_status");
    private static final String STORED = "ChevronFeStored";
    private static final String MAX = "ChevronFeMax";
    private static final String HULL = "ChevronHull";
    private static final String MAX_HULL = "ChevronMaxHull";

    @Override
    public void register(IWailaCommonRegistration registration) {
        EnergyData data = new EnergyData();
        registration.registerBlockDataProvider(data, NaquadahGeneratorBlockEntity.class);
        registration.registerBlockDataProvider(data, ReactorControllerBlockEntity.class);
        registration.registerBlockDataProvider(data, PowerRelayBlockEntity.class);
        registration.registerBlockDataProvider(data, DialingComputerBlockEntity.class);
        registration.registerEntityDataProvider(new ShipData(), ShipEntity.class);
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        EnergyComponent energy = new EnergyComponent();
        registration.registerBlockComponent(energy, NaquadahGeneratorBlock.class);
        registration.registerBlockComponent(energy, ReactorControllerBlock.class);
        registration.registerBlockComponent(energy, PowerRelayBlock.class);
        registration.registerBlockComponent(energy, DialingComputerBlock.class);
        registration.registerEntityComponent(new ShipComponent(), ShipEntity.class);
    }

    private static final class EnergyData implements IServerDataProvider<BlockAccessor> {
        @Override
        public ResourceLocation getUid() {
            return FE_UID;
        }

        @Override
        public void appendServerData(CompoundTag tag, BlockAccessor accessor) {
            int stored = -1;
            int max = 0;
            Object be = accessor.getBlockEntity();
            if (be instanceof NaquadahGeneratorBlockEntity generator) {
                stored = generator.getEnergyStorage().getEnergyStored();
                max = generator.getEnergyStorage().getMaxEnergyStored();
            } else if (be instanceof ReactorControllerBlockEntity reactor) {
                stored = reactor.getEnergyStorage().getEnergyStored();
                max = reactor.getEnergyStorage().getMaxEnergyStored();
            } else if (be instanceof PowerRelayBlockEntity relay) {
                stored = relay.getEnergyStorage().getEnergyStored();
                max = relay.getEnergyStorage().getMaxEnergyStored();
            } else if (be instanceof DialingComputerBlockEntity computer) {
                stored = computer.getEnergyStorage().getEnergyStored();
                max = computer.getEnergyStorage().getMaxEnergyStored();
            }
            if (stored >= 0) {
                tag.putInt(STORED, stored);
                tag.putInt(MAX, max);
            }
        }
    }

    private static final class EnergyComponent implements IComponentProvider<BlockAccessor> {
        @Override
        public ResourceLocation getUid() {
            return FE_UID;
        }

        @Override
        public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
            CompoundTag tag = accessor.getServerData();
            if (tag.contains(STORED)) {
                tooltip.add(Component.translatable("jade.chevron.fe", tag.getInt(STORED), tag.getInt(MAX)));
            }
        }
    }

    private static final class ShipData implements IServerDataProvider<EntityAccessor> {
        @Override
        public ResourceLocation getUid() {
            return SHIP_UID;
        }

        @Override
        public void appendServerData(CompoundTag tag, EntityAccessor accessor) {
            if (accessor.getEntity() instanceof ShipEntity ship) {
                tag.putFloat(HULL, ship.getHull());
                tag.putFloat(MAX_HULL, ship.getMaxHull());
            }
        }
    }

    private static final class ShipComponent implements IComponentProvider<EntityAccessor> {
        @Override
        public ResourceLocation getUid() {
            return SHIP_UID;
        }

        @Override
        public void appendTooltip(ITooltip tooltip, EntityAccessor accessor, IPluginConfig config) {
            CompoundTag tag = accessor.getServerData();
            if (tag.contains(HULL)) {
                tooltip.add(Component.translatable("jade.chevron.ship",
                        String.format("%.0f", tag.getFloat(HULL)), String.format("%.0f", tag.getFloat(MAX_HULL))));
            }
        }
    }

    private ChevronJadePlugin() {
    }
}
