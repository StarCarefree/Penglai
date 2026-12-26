package cn.star.penglai.mixin.client;

import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public abstract class DynamicQaMouseMixin {
    @Inject(method = "grabMouse()V", at = @At("HEAD"), cancellable = true)
    private void penglai$skipGrabMouseInQa(CallbackInfo ci) {
        if (Boolean.getBoolean("penglai.dynamicQa")) {
            ci.cancel();
        }
    }
}
