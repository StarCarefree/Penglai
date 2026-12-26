package cn.star.penglai.mixin.client;

import com.mojang.blaze3d.platform.Window;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Window.class)
public abstract class DynamicQaWindowMixin {
    @Shadow
    @Final
    private long window;

    @Shadow
    private boolean fullscreen;

    @Shadow
    private int x;

    @Shadow
    private int y;

    @Shadow
    private int windowedX;

    @Shadow
    private int windowedY;

    @Shadow
    private int width;

    @Shadow
    private int height;

    @Shadow
    private int windowedWidth;

    @Shadow
    private int windowedHeight;

    @Shadow
    private int framebufferWidth;

    @Shadow
    private int framebufferHeight;

    @Inject(
            method = "<init>(Lcom/mojang/blaze3d/platform/WindowEventHandler;Lcom/mojang/blaze3d/platform/ScreenManager;Lcom/mojang/blaze3d/platform/DisplayData;Ljava/lang/String;Ljava/lang/String;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/neoforged/fml/loading/ImmediateWindowHandler;setupMinecraftWindow(Ljava/util/function/IntSupplier;Ljava/util/function/IntSupplier;Ljava/util/function/Supplier;Ljava/util/function/LongSupplier;)J",
                    shift = At.Shift.BEFORE,
                    remap = false
            ),
            remap = false
    )
    private void penglai$hideQaWindowBeforeCreate(CallbackInfo ci) {
        if (!Boolean.getBoolean("penglai.dynamicQa")) {
            return;
        }
        GLFW.glfwWindowHint(GLFW.GLFW_VISIBLE, GLFW.GLFW_FALSE);
        GLFW.glfwWindowHint(GLFW.GLFW_FOCUSED, GLFW.GLFW_FALSE);
        GLFW.glfwWindowHint(GLFW.GLFW_FOCUS_ON_SHOW, GLFW.GLFW_FALSE);
    }

    @Inject(method = "setMode()V", at = @At("HEAD"), cancellable = true)
    private void penglai$preventSetModeShowInQa(CallbackInfo ci) {
        if (!Boolean.getBoolean("penglai.dynamicQa") || this.fullscreen || this.window == 0L) {
            return;
        }
        if (GLFW.glfwGetWindowMonitor(this.window) == 0L) {
            // Win32 下 glfwSetWindowMonitor 会意外显现/激活隐藏窗口，仅同步尺寸字段即可
            this.x = this.windowedX;
            this.y = this.windowedY;
            this.width = Math.max(1, this.windowedWidth);
            this.height = Math.max(1, this.windowedHeight);
            GLFW.glfwSetWindowSize(this.window, this.width, this.height);
            ci.cancel();
        }
    }

    @Inject(method = "refreshFramebufferSize()V", at = @At("TAIL"))
    private void penglai$fallbackHiddenFramebufferSize(CallbackInfo ci) {
        if (!Boolean.getBoolean("penglai.dynamicQa")) {
            return;
        }
        if (this.framebufferWidth <= 1) {
            this.framebufferWidth = Math.max(1, this.width > 1 ? this.width : this.windowedWidth);
        }
        if (this.framebufferHeight <= 1) {
            this.framebufferHeight = Math.max(1, this.height > 1 ? this.height : this.windowedHeight);
        }
    }
}
