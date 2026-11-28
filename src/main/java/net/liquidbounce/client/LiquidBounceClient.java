package net.liquidbounce.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.liquidbounce.client.config.LiquidConfig;
import net.liquidbounce.client.gui.LiquidMainScreen;
import net.liquidbounce.client.hud.HudManager;
import net.liquidbounce.client.render.Particle3DManager;
import net.liquidbounce.client.render.WorldVisualsRenderer;
import net.liquidbounce.client.tools.MacroManager;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.ActionResult;

public class LiquidBounceClient implements ClientModInitializer {
    public static final String MOD_ID = "liquidbounce";
    public static KeyBinding openMenuKey;

    @Override
    public void onInitializeClient() {
        LiquidConfig.load();

        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.liquidbounce.open_menu",
                InputUtil.Type.KEYSYM,
                LiquidConfig.get().menuKeyCode,
                "category.liquidbounce"
        ));

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (world.isClient && entity instanceof LivingEntity living) {
                HudManager.setTarget(living);
            }
            return ActionResult.PASS;
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;

            while (openMenuKey.wasPressed()) {
                client.setScreen(new LiquidMainScreen());
            }

            HudManager.tick(client);
            Particle3DManager.tick(client);
            MacroManager.tick(client);
        });

        HudRenderCallback.EVENT.register((drawContext, tickCounter) -> {
            HudManager.render(drawContext, tickCounter.getTickDelta(true));
        });

        WorldRenderEvents.AFTER_ENTITIES.register(context -> {
            WorldVisualsRenderer.renderBetterNear(context);
            Particle3DManager.render(context);
        });
    }

    public static void updateMenuKey(int glfwKeyCode) {
        LiquidConfig.get().menuKeyCode = glfwKeyCode;
        openMenuKey.setBoundKey(InputUtil.Type.KEYSYM.createFromCode(glfwKeyCode));
        KeyBinding.updateKeysByCode();
        LiquidConfig.save();
    }
}
