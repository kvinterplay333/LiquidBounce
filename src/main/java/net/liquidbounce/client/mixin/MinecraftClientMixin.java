package net.liquidbounce.client.mixin;

import net.liquidbounce.client.config.LiquidConfig;
import net.liquidbounce.client.hud.HudManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.SignEditScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MinecraftClient.class)
public class MinecraftClientMixin {
    @Shadow private int itemUseCooldown;
    @Shadow protected int attackCooldown;

    @Inject(method = "doAttack", at = @At("HEAD"))
    private void onDoAttack(CallbackInfoReturnable<Boolean> cir) {
        HudManager.registerLeftClick();
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void onTickTail(CallbackInfo ci) {
        LiquidConfig cfg = LiquidConfig.get();
        if (cfg.fastUseEnabled && this.itemUseCooldown > cfg.fastUseTicks) {
            this.itemUseCooldown = cfg.fastUseTicks;
        }
        if (cfg.fastBreakEnabled && this.attackCooldown > cfg.fastBreakTicks) {
            this.attackCooldown = cfg.fastBreakTicks;
        }
    }

    @Inject(method = "setScreen", at = @At("HEAD"), cancellable = true)
    private void onSetScreen(Screen screen, CallbackInfo ci) {
        if (LiquidConfig.get().noSignGuiEnabled && screen instanceof SignEditScreen) {
            ci.cancel();
        }
    }
}
