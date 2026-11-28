package net.liquidbounce.client.render;

import net.liquidbounce.client.config.LiquidConfig;
import net.minecraft.client.MinecraftClient;

public class WorldVisualsRenderer {
    public static void renderBetterNear() {
        LiquidConfig cfg = LiquidConfig.get();
        MinecraftClient client = MinecraftClient.getInstance();
        if (!cfg.betterNearEnabled || client.world == null || client.player == null) return;
    }
}
