package net.liquidbounce.client.mixin;

import net.liquidbounce.client.config.LiquidConfig;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public class HeldItemRendererMixin {
    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"), cancellable = true)
    private void onRenderFirstPerson(AbstractClientPlayerEntity player, float tickDelta, float pitch,
                                     Hand hand, float swingProgress, ItemStack item, float equipProgress,
                                     MatrixStack matrices, OrderedRenderCommandQueue queue, int light, CallbackInfo ci) {
        LiquidConfig cfg = LiquidConfig.get();
        if (!cfg.handEnabled) {
            ci.cancel();
            return;
        }
        matrices.translate(cfg.handX, cfg.handY, cfg.handZ);
        matrices.scale(cfg.handScale, cfg.handScale, cfg.handScale);
    }
}
