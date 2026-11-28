package net.liquidbounce.client.render;

import net.liquidbounce.client.LiquidBounceClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;

public class DynamicTextureManager {
    private static Identifier customSkinId;

    public static Identifier getCustomSkinId() {
        return customSkinId;
    }

    public static void applyPngToHeldItem(String filePath) {
        File file = new File(filePath);
        if (!file.exists()) return;
        try (InputStream in = new FileInputStream(file)) {
            NativeImage image = NativeImage.read(in);
            Identifier target = Identifier.of("minecraft", "textures/item/diamond_sword.png");
            MinecraftClient.getInstance().getTextureManager().registerTexture(target, new NativeImageBackedTexture(target::toString, image));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void applyCanvasToHeldItem(int[][] argbPixels) {
        int size = 16;
        NativeImage image = new NativeImage(size, size, true);
        for (int x = 0; x < size; x++) {
            for (int y = 0; y < size; y++) {
                int argb = argbPixels[x][y];
                int a = (argb >>> 24) & 0xFF;
                int r = (argb >>> 16) & 0xFF;
                int g = (argb >>> 8) & 0xFF;
                int b = argb & 0xFF;
                int abgr = (a << 24) | (b << 16) | (g << 8) | r;
                image.setColor(x, y, abgr);
            }
        }
        Identifier target = Identifier.of("minecraft", "textures/item/diamond_sword.png");
        MinecraftClient.getInstance().getTextureManager().registerTexture(target, new NativeImageBackedTexture(target::toString, image));
    }

    public static void loadCustomPlayerSkin(String filePath) {
        File file = new File(filePath);
        if (!file.exists()) return;
        try (InputStream in = new FileInputStream(file)) {
            NativeImage image = NativeImage.read(in);
            customSkinId = Identifier.of(LiquidBounceClient.MOD_ID, "custom_player_skin");
            MinecraftClient.getInstance().getTextureManager().registerTexture(customSkinId, new NativeImageBackedTexture(customSkinId::toString, image));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
