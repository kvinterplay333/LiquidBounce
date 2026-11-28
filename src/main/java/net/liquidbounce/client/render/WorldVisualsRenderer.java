package net.liquidbounce.client.render;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.liquidbounce.client.config.LiquidConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public class WorldVisualsRenderer {
    public static void renderBetterNear(WorldRenderContext context) {
        LiquidConfig cfg = LiquidConfig.get();
        MinecraftClient client = MinecraftClient.getInstance();
        if (!cfg.betterNearEnabled || client.world == null || client.player == null) return;

        MatrixStack matrices = context.matrixStack();
        VertexConsumerProvider consumers = context.consumers();
        if (matrices == null || consumers == null) return;

        Vec3d cam = context.camera().getPos();
        VertexConsumer buffer = consumers.getBuffer(RenderLayer.getLines());

        matrices.push();
        matrices.translate(-cam.x, -cam.y, -cam.z);

        for (Entity entity : client.world.getEntities()) {
            if (entity == client.player || !(entity instanceof LivingEntity)) continue;
            if (entity.distanceTo(client.player) > cfg.betterNearRange) continue;
            if (!client.player.canSee(entity)) continue;

            Box box = entity.getBoundingBox();
            WorldRenderer.drawBox(matrices, buffer, box, 0.2f, 0.9f, 0.6f, 0.8f);
        }

        matrices.pop();
    }
}
