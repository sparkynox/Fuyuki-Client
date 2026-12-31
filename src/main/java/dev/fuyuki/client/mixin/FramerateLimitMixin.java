package dev.fuyuki.client.mixin;

import dev.fuyuki.client.config.FuyukiConfig;
import net.minecraft.client.Minecraft;
//? if >=1.21.2 {
/*import com.mojang.blaze3d.platform.FramerateLimitTracker;
*///?}
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

//? if >=1.21.2 {
/*@Mixin(FramerateLimitTracker.class)
public abstract class FramerateLimitMixin {
    @Inject(method = "getFramerateLimit", at = @At("HEAD"), cancellable = true)
    private void fuyuki$throttleUnfocused(CallbackInfoReturnable<Integer> cir) {
        FuyukiConfig cfg = FuyukiConfig.get();
        if (cfg.idleFpsLimit && !Minecraft.getInstance().isWindowActive()) {
            cir.setReturnValue(cfg.unfocusedFps);
        }
    }
}
*///?} else {
@Mixin(Minecraft.class)
public abstract class FramerateLimitMixin {
    @Inject(method = "getFramerateLimit", at = @At("HEAD"), cancellable = true)
    private void fuyuki$throttleUnfocused(CallbackInfoReturnable<Integer> cir) {
        FuyukiConfig cfg = FuyukiConfig.get();
        if (cfg.idleFpsLimit && !((Minecraft) (Object) this).isWindowActive()) {
            cir.setReturnValue(cfg.unfocusedFps);
        }
    }
}
//?}
