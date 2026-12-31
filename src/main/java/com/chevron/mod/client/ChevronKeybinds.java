package com.chevron.mod.client;

import com.chevron.mod.Chevron;
import com.chevron.mod.network.ReloadGunPayload;
import com.chevron.mod.network.ShipFirePayload;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/**
 * Chevron key bindings: R reloads the held gun, G fires the piloted ship's weapon.
 */
@EventBusSubscriber(modid = Chevron.MOD_ID, value = Dist.CLIENT)
public final class ChevronKeybinds {
    public static final KeyMapping RELOAD = new KeyMapping("key.chevron.reload",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_R, "key.categories.chevron");
    public static final KeyMapping SHIP_FIRE = new KeyMapping("key.chevron.ship_fire",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, "key.categories.chevron");

    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(RELOAD);
        event.register(SHIP_FIRE);
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        while (RELOAD.consumeClick()) {
            PacketDistributor.sendToServer(ReloadGunPayload.INSTANCE);
        }
        while (SHIP_FIRE.consumeClick()) {
            PacketDistributor.sendToServer(ShipFirePayload.INSTANCE);
        }
    }

    private ChevronKeybinds() {
    }
}
