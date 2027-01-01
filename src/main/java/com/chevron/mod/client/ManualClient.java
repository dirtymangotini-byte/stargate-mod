package com.chevron.mod.client;

/** Client-only helper to open the field manual screen from common item code. */
public final class ManualClient {
    public static void open(int page) {
        net.minecraft.client.Minecraft.getInstance().setScreen(new ManualScreen(page));
    }

    private ManualClient() {
    }
}
