package com.chevron.mod.registry;

import com.chevron.mod.Chevron;
import com.chevron.mod.menu.DhdInventoryMenu;
import com.chevron.mod.menu.DhdMenu;
import com.chevron.mod.menu.ShipCargoMenu;
import com.chevron.mod.menu.RingMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, Chevron.MOD_ID);

    public static final DeferredHolder<MenuType<?>, MenuType<DhdMenu>> DHD = MENUS.register("dhd",
            () -> IMenuTypeExtension.create((id, inventory, buffer) ->
                    new DhdMenu(id, buffer.readBlockPos(), buffer.readBoolean(), buffer.readBoolean())));

    public static final DeferredHolder<MenuType<?>, MenuType<DhdInventoryMenu>> DHD_INVENTORY = MENUS.register("dhd_inventory",
            () -> IMenuTypeExtension.create(DhdInventoryMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<ShipCargoMenu>> SHIP_CARGO = MENUS.register("ship_cargo",
            () -> IMenuTypeExtension.create((id, inventory, buffer) ->
                    ShipCargoMenu.client(id, inventory, buffer.readInt())));

    public static final DeferredHolder<MenuType<?>, MenuType<RingMenu>> RING = MENUS.register("ring",
            () -> IMenuTypeExtension.create((id, inventory, buffer) -> new RingMenu(id, buffer.readBlockPos())));

    private ModMenus() {
    }
}
