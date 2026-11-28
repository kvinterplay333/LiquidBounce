package net.liquidbounce.client.mixin;

import net.liquidbounce.client.hud.HudManager;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientWorld.class)
public class ClientWorldMixin {
    @Inject(method = "setTimeOfDay", at = @At("HEAD"), cancellable = true, require = 0)
private void onTimeUpdate(long timeOfDay, CallbackInfo ci) {
        HudManager.onWorldTimeUpdate();
    }
}
