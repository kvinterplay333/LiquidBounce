package net.liquidbounce.client.render;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.liquidbounce.client.config.LiquidConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public class Particle3DManager {
    private static class Particle3D {
        Vec3d pos;
        Vec3d vel;
        int age;
        int maxAge;

        Particle3D(Vec3d pos, Vec3d vel, int maxAge) {
            this.pos = pos;
            this.vel = vel;
            this.maxAge = maxAge;
        }
    }

    private static final List<Particle3D> particles = new ArrayList<>();
    private static final Random random = new Random();

    public static void tick(MinecraftClient client) {
        LiquidConfig cfg = LiquidConfig.get();
        if (!cfg.particles3DEnabled || client.player == null) {
            particles.clear();
            return;
        }

        for (int i = 0; i < Math.min(cfg.particleCount, 50); i++) {
            if (particles.size() >= cfg.particleCount * 3) break;
            double ox = (random.nextDouble() - 0.5) * 3.0;
            double oy = random.nextDouble() * 2.0;
            double oz = (random.nextDouble() - 0.5) * 3.0;
            Vec3d spawn = client.player.getPos().add(ox, oy, oz);
            Vec3d vel = new Vec3d((random.nextDouble() - 0.5) * 0.04, 0.02, (random.nextDouble() - 0.5) * 0.04);
            particles.add(new Particle3D(spawn, vel, 60 + random.nextInt(40)));
        }

        Iterator<Particle3D> it = particles.iterator();
        while (it.hasNext()) {
            Particle3D p = it.next();
            p.age++;
            if (p.age >= p.maxAge) {
                it.remove();
                continue;
            }
            switch (cfg.particleFallMode) {
                case "GRAVITY" -> p.vel = p.vel.add(0, -0.008, 0);
                case "RISE" -> p.vel = new Vec3d(p.vel.x, 0.015, p.vel.z);
                case "BOUNCE" -> {
                    p.vel = p.vel.add(0, -0.01, 0);
                    BlockPos bp = BlockPos.ofFloored(p.pos.add(0, p.vel.y, 0));
                    if (client.world != null && client.world.getBlockState(bp).isSolidBlock(client.world, bp)) {
                        p.vel = new Vec3d(p.vel.x, Math.abs(p.vel.y) * 0.8, p.vel.z);
                    }
                }
                default -> {
                    double hoverY = Math.sin((p.age + client.player.age) * 0.15) * 0.01;
                    p.vel = new Vec3d(Math.cos(p.age * 0.1) * 0.01, hoverY, Math.sin(p.age * 0.1) * 0.01);
                }
            }
            p.pos = p.pos.add(p.vel);
        }
    }

    public static void render(WorldRenderContext context) {
        LiquidConfig cfg = LiquidConfig.get();
        if (!cfg.particles3DEnabled || particles.isEmpty()) return;

        MatrixStack matrices = context.matrixStack();
        VertexConsumerProvider consumers = context.consumers();
        if (matrices == null || consumers == null) return;

        Vec3d cam = context.camera().getPos();
        VertexConsumer buffer = consumers.getBuffer(RenderLayer.getLines());

        matrices.push();
        matrices.translate(-cam.x, -cam.y, -cam.z);

        for (Particle3D p : particles) {
            double s = 0.12;
            Box box = new Box(p.pos.x - s, p.pos.y - s, p.pos.z - s, p.pos.x + s, p.pos.y + s, p.pos.z + s);
            WorldRenderer.drawBox(matrices, buffer, box, 0.12f, 0.56f, 1.0f, 0.85f);
        }

        matrices.pop();
    }
}
