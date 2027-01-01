package com.chevron.mod.client;

/** Client-only helper to open the MALP remote screen from common item code. */
public final class MalpClient {
    public static void open() {
        net.minecraft.client.Minecraft.getInstance().setScreen(new MalpScreen());
    }

    private MalpClient() {
    }
}
