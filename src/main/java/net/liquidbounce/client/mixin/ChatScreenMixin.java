package net.liquidbounce.client.mixin;

import net.liquidbounce.client.hud.HudManager;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.screen.ChatScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ChatScreen.class)
public class ChatScreenMixin {
    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void onMouseClick(Click click, boolean doubled, CallbackInfoReturnable<Boolean> cir) {
        if (HudManager.handleChatMouseClick(click.x(), click.y(), click.button())) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "mouseDragged", at = @At("HEAD"), cancellable = true, require = 0)
    private void onMouseDrag(Click click, double deltaX, double deltaY, CallbackInfoReturnable<Boolean> cir) {
        if (HudManager.handleChatMouseDrag(click.x(), click.y())) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "mouseReleased", at = @At("HEAD"), require = 0)
    private void onMouseRelease(Click click, CallbackInfoReturnable<Boolean> cir) {
        HudManager.handleChatMouseRelease();
    }
}
