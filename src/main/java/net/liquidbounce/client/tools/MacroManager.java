package net.liquidbounce.client.tools;

import net.liquidbounce.client.config.LiquidConfig;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;

import java.util.HashMap;
import java.util.Map;

public class MacroManager {
    private static final Map<Integer, Boolean> prevPressed = new HashMap<>();

    public static void tick(MinecraftClient client) {
        if (client.player == null || client.currentScreen != null) return;
        long handle = client.getWindow().getHandle();

        for (Map.Entry<Integer, String> entry : LiquidConfig.get().macros.entrySet()) {
            int key = entry.getKey();
            String cmd = entry.getValue();
            boolean down = GLFW.glfwGetKey(handle, key) == GLFW.GLFW_PRESS;
            boolean wasDown = prevPressed.getOrDefault(key, false);

            if (down && !wasDown && cmd != null && !cmd.isBlank()) {
                if (cmd.startsWith("/")) {
                    client.player.networkHandler.sendChatCommand(cmd.substring(1));
                } else {
                    client.player.networkHandler.sendChatMessage(cmd);
                }
            }
            prevPressed.put(key, down);
        }
    }
}
