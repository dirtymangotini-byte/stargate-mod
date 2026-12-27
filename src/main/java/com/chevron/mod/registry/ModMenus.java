package com.chevron.mod.registry;

import com.chevron.mod.Chevron;
import com.chevron.mod.menu.DhdMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, Chevron.MOD_ID);

    public static final DeferredHolder<MenuType<?>, MenuType<DhdMenu>> DHD = MENUS.register("dhd",
            () -> IMenuTypeExtension.create((id, inventory, buffer) ->
                    new DhdMenu(id, buffer.readBlockPos(), buffer.readBoolean())));

    private ModMenus() {
    }
}
