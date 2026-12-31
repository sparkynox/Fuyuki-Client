package dev.fuyuki.client.mixin;

import dev.fuyuki.client.config.FuyukiConfig;
import dev.fuyuki.client.ui.FuyukiScreen;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
//? if >=1.21.9 {
/*import net.minecraft.client.input.KeyEvent;
*///?}
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardHandler.class)
public abstract class KeyboardHandlerMixin {
    @Shadow
    @Final
    private Minecraft minecraft;

    //? if >=1.21.9 {
    /*@Inject(method = "keyPress", at = @At("HEAD"), cancellable = true)
    private void fuyuki$openMenuKey(long window, int action, KeyEvent event, CallbackInfo ci) {
        if (window != minecraft.getWindow().handle()) return;
        if (action == GLFW.GLFW_PRESS && minecraft.screen == null && event.key() == FuyukiConfig.get().menuKey) {
            minecraft.setScreen(new FuyukiScreen(null));
            ci.cancel();
        }
    }
    *///?} else {
    @Inject(method = "keyPress", at = @At("HEAD"), cancellable = true)
    private void fuyuki$openMenuKey(long window, int key, int scanCode, int action, int modifiers, CallbackInfo ci) {
        if (window != minecraft.getWindow().getWindow()) return;
        if (action == GLFW.GLFW_PRESS && minecraft.screen == null && key == FuyukiConfig.get().menuKey) {
            minecraft.setScreen(new FuyukiScreen(null));
            ci.cancel();
        }
    }
    //?}
}
