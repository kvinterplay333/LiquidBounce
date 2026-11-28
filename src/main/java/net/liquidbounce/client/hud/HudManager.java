package net.liquidbounce.client.hud;

import net.liquidbounce.client.config.LiquidConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.List;

public class HudManager {
    private static LivingEntity currentTarget;
    private static long lastHitTime = 0;

    private static final List<Long> leftClicks = new ArrayList<>();
    private static double currentSpeedBps = 0.0;
    private static float estimatedTps = 20.0f;
    private static long lastWorldTickMs = 0L;

    private static String draggingElement = null;
    private static int dragOffsetX = 0;
    private static int dragOffsetY = 0;

    public static void setTarget(LivingEntity target) {
        currentTarget = target;
        lastHitTime = System.currentTimeMillis();
    }

    public static void registerLeftClick() {
        leftClicks.add(System.currentTimeMillis());
    }

    public static void onWorldTimeUpdate() {
        long now = System.currentTimeMillis();
        if (lastWorldTickMs > 0L) {
            long diff = now - lastWorldTickMs;
            if (diff > 0) {
                float rawTps = 1000.0f / (diff / 20.0f);
                estimatedTps = Math.max(1.0f, Math.min(20.0f, rawTps));
            }
        }
        lastWorldTickMs = now;
    }

    public static void tick(MinecraftClient client) {
        long now = System.currentTimeMillis();
        leftClicks.removeIf(t -> now - t > 1000L);

        if (client.player != null) {
            Vec3d v = client.player.getVelocity();
            double horiz = Math.sqrt(v.x * v.x + v.z * v.z);
            currentSpeedBps = horiz * 20.0;
        }

        if (currentTarget != null && (!currentTarget.isAlive() || now - lastHitTime > 5000L)) {
            currentTarget = null;
        }
    }

    public static void render(DrawContext context, float tickDelta) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.textRenderer == null) return;

        LiquidConfig cfg = LiquidConfig.get();
        boolean chatOpen = client.currentScreen instanceof ChatScreen;

        if (cfg.watermarkEnabled) {
            List<String> parts = new ArrayList<>();
            parts.add("LiquidBounce");
            if (cfg.showServer) {
                String server = client.isInSingleplayer()
                        ? "Singleplayer"
                        : (client.getCurrentServerEntry() != null ? client.getCurrentServerEntry().address : "Multiplayer");
                parts.add("Srv: " + server);
            }
            if (cfg.showFps) parts.add("FPS: " + client.getCurrentFps());
            if (cfg.showTps) parts.add(String.format("TPS: %.1f", estimatedTps));
            if (cfg.showCps) parts.add("CPS: " + leftClicks.size());
            if (cfg.showPing && client.getNetworkHandler() != null && client.getNetworkHandler().getPlayerListEntry(client.player.getUuid()) != null) {
                int ping = client.getNetworkHandler().getPlayerListEntry(client.player.getUuid()).getLatency();
                parts.add("Ping: " + ping + "ms");
            }
            if (cfg.showSpeed) parts.add(String.format("Speed: %.1f b/s", currentSpeedBps));

            String line = String.join(" | ", parts);
            int w = client.textRenderer.getWidth(line) + 22;
            int h = 18;
            int x = cfg.watermarkX;
            int y = cfg.watermarkY;

            context.fill(x, y, x + w, y + h, 0xAA0B1320);
            context.fill(x + 5, y + 6, x + 13, y + 14, 0xFF1E90FF);
            context.fill(x + 7, y + 3, x + 11, y + 7, 0xFF1E90FF);
            context.drawTextWithShadow(client.textRenderer, line, x + 17, y + 5, 0xFFFFFFFF);

            if (chatOpen) drawDragFrame(context, client, x, y, w, h, "WaterMark");
        }

        if (cfg.targetHudEnabled && currentTarget != null) {
            int tx = cfg.targetHudX;
            int ty = cfg.targetHudY;
            int tw = 140;
            int th = 36;
            context.fill(tx, ty, tx + tw, ty + th, 0xBB10141C);
            String name = currentTarget.getName().getString();
            float hp = Math.max(0f, currentTarget.getHealth());
            float maxHp = Math.max(1f, currentTarget.getMaxHealth());
            context.drawTextWithShadow(client.textRenderer, name, tx + 6, ty + 6, 0xFFFFFFFF);
            context.drawTextWithShadow(client.textRenderer, String.format("HP: %.1f / %.1f", hp, maxHp), tx + 6, ty + 18, 0xFFFF6B6B);

            int barW = (int) ((tw - 12) * Math.min(1f, hp / maxHp));
            context.fill(tx + 6, ty + 30, tx + tw - 6, ty + 33, 0xFF333333);
            context.fill(tx + 6, ty + 30, tx + 6 + barW, ty + 33, 0xFF1E90FF);

            if (chatOpen) drawDragFrame(context, client, tx, ty, tw, th, "TargetHUD");
        }

        if (cfg.virtualKeyboardEnabled) {
            int vx = cfg.vkX;
            int vy = cfg.vkY;
            String[] keys = {"W", "A", "S", "D", "SPACE"};
            int kx = vx;
            for (String k : keys) {
                int kw = client.textRenderer.getWidth(k) + 10;
                context.fill(kx, vy, kx + kw, vy + 16, 0xAA18202C);
                context.drawCenteredTextWithShadow(client.textRenderer, k, kx + kw / 2, vy + 4, 0xFFFFFFFF);
                kx += kw + 3;
            }
            if (chatOpen) drawDragFrame(context, client, vx, vy, kx - vx, 16, "VirtualKeyboard");
        }

        if (chatOpen) {
            int bx = client.getWindow().getScaledWidth() - 120 + cfg.boardOffsetX;
            int by = client.getWindow().getScaledHeight() / 2 - 40 + cfg.boardOffsetY;
            drawDragFrame(context, client, bx, by, 110, 80, "Board");

            int hx = client.getWindow().getScaledWidth() - 90 + (int) (cfg.handX * 80);
            int hy = client.getWindow().getScaledHeight() - 60 - (int) (cfg.handY * 80);
            drawDragFrame(context, client, hx, hy, 70, 40, "Рука");
        }
    }

    private static void drawDragFrame(DrawContext context, MinecraftClient client, int x, int y, int w, int h, String label) {
        context.fill(x - 1, y - 1, x + w + 1, y, 0xFF1E90FF);
        context.fill(x - 1, y + h, x + w + 1, y + h + 1, 0xFF1E90FF);
        context.fill(x - 1, y, x, y + h, 0xFF1E90FF);
        context.fill(x + w, y, x + w + 1, y + h, 0xFF1E90FF);
        context.drawTextWithShadow(client.textRenderer, label, x, y - 10, 0xFF7CC4FF);
    }

    public static boolean handleChatMouseClick(double mouseX, double mouseY, int button) {
        LiquidConfig cfg = LiquidConfig.get();
        MinecraftClient client = MinecraftClient.getInstance();
        int mx = (int) mouseX;
        int my = (int) mouseY;

        if (button == 1 && inside(mx, my, cfg.watermarkX, cfg.watermarkY, 180, 18)) {
            cfg.watermarkEnabled = !cfg.watermarkEnabled;
            LiquidConfig.save();
            return true;
        }

        if (button == 0) {
            if (inside(mx, my, cfg.watermarkX, cfg.watermarkY, 200, 18)) {
                draggingElement = "watermark";
                dragOffsetX = mx - cfg.watermarkX;
                dragOffsetY = my - cfg.watermarkY;
                return true;
            }
            if (inside(mx, my, cfg.targetHudX, cfg.targetHudY, 140, 36)) {
                draggingElement = "targetHud";
                dragOffsetX = mx - cfg.targetHudX;
                dragOffsetY = my - cfg.targetHudY;
                return true;
            }
            if (cfg.virtualKeyboardEnabled && inside(mx, my, cfg.vkX, cfg.vkY, 150, 16)) {
                draggingElement = "vk";
                dragOffsetX = mx - cfg.vkX;
                dragOffsetY = my - cfg.vkY;
                return true;
            }
            int bx = client.getWindow().getScaledWidth() - 120 + cfg.boardOffsetX;
            int by = client.getWindow().getScaledHeight() / 2 - 40 + cfg.boardOffsetY;
            if (inside(mx, my, bx, by, 110, 80)) {
                draggingElement = "board";
                dragOffsetX = mx - cfg.boardOffsetX;
                dragOffsetY = my - cfg.boardOffsetY;
                return true;
            }
            int hx = client.getWindow().getScaledWidth() - 90 + (int) (cfg.handX * 80);
            int hy = client.getWindow().getScaledHeight() - 60 - (int) (cfg.handY * 80);
            if (inside(mx, my, hx, hy, 70, 40)) {
                draggingElement = "hand";
                dragOffsetX = mx - (int) (cfg.handX * 80);
                dragOffsetY = my - (int) (cfg.handY * 80);
                return true;
            }
        }
        return false;
    }

    public static boolean handleChatMouseDrag(double mouseX, double mouseY) {
        if (draggingElement == null) return false;
        LiquidConfig cfg = LiquidConfig.get();
        int mx = (int) mouseX;
        int my = (int) mouseY;

        switch (draggingElement) {
            case "watermark" -> { cfg.watermarkX = mx - dragOffsetX; cfg.watermarkY = my - dragOffsetY; }
            case "targetHud" -> { cfg.targetHudX = mx - dragOffsetX; cfg.targetHudY = my - dragOffsetY; }
            case "vk" -> { cfg.vkX = mx - dragOffsetX; cfg.vkY = my - dragOffsetY; }
            case "board" -> { cfg.boardOffsetX = mx - dragOffsetX; cfg.boardOffsetY = my - dragOffsetY; }
            case "hand" -> {
                cfg.handX = Math.max(-1.0f, Math.min(1.0f, (mx - dragOffsetX) / 80.0f));
                cfg.handY = Math.max(-1.0f, Math.min(1.0f, (my - dragOffsetY) / 80.0f));
            }
        }
        return true;
    }

    public static void handleChatMouseRelease() {
        if (draggingElement != null) {
            draggingElement = null;
            LiquidConfig.save();
        }
    }

    private static boolean inside(int mx, int my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }
}
