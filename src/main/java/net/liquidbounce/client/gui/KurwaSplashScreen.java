package net.liquidbounce.client.gui;

import net.liquidbounce.client.config.LiquidConfig;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.text.Text;

public class KurwaSplashScreen extends Screen {
    private static final long DURATION_MS = 15_000L;
    private final long startTime;

    public KurwaSplashScreen() {
        super(Text.literal("Kurwa Splash"));
        this.startTime = System.currentTimeMillis();
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        long elapsed = System.currentTimeMillis() - startTime;
        float progress = Math.min(1.0f, (float) elapsed / DURATION_MS);

        context.fill(0, 0, this.width, this.height, 0xFF0B101B);

        var matrices = context.getMatrices();
        matrices.pushMatrix();
        float scale = 4.5f;
        matrices.scale(scale, scale);
        String title = "Kurwa";
        int textWidth = this.textRenderer.getWidth(title);
        int x = (int) ((this.width / 2.0f / scale) - (textWidth / 2.0f));
        int y = (int) ((this.height / 2.0f / scale) - 18);
        context.drawTextWithShadow(this.textRenderer, title, x, y, 0xFF1E90FF);
        matrices.popMatrix();

        int barWidth = 240;
        int barHeight = 8;
        int barX = (this.width - barWidth) / 2;
        int barY = this.height / 2 + 25;

        context.fill(barX - 1, barY - 1, barX + barWidth + 1, barY + barHeight + 1, 0xFF2B3A55);
        context.fill(barX, barY, barX + (int) (barWidth * progress), barY + barHeight, 0xFF1E90FF);

        int secondsLeft = Math.max(0, (int) Math.ceil((DURATION_MS - elapsed) / 1000.0));
        String status = "LiquidBounce 8.12 Beta — Загрузка (" + secondsLeft + " сек.)";
        context.drawCenteredTextWithShadow(this.textRenderer, status, this.width / 2, barY + 16, 0xFFAEC6FF);

        if (elapsed >= DURATION_MS && this.client != null) {
            LiquidConfig.get().firstLaunchCompleted = true;
            LiquidConfig.save();
            this.client.setScreen(new TitleScreen());
        }
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }
}
