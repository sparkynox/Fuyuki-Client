package dev.fuyuki.client.mixin;

import dev.fuyuki.client.config.FuyukiConfig;
import dev.fuyuki.client.core.FastMath;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Mth.class)
public abstract class MthMixin {
    //? if >=1.21.11 {
    /*@Inject(method = "sin(D)F", at = @At("HEAD"), cancellable = true)
    private static void fuyuki$fastSin(double value, CallbackInfoReturnable<Float> cir) {
        if (FuyukiConfig.get().fastMath) {
            cir.setReturnValue(FastMath.sin((float) value));
        }
    }

    @Inject(method = "cos(D)F", at = @At("HEAD"), cancellable = true)
    private static void fuyuki$fastCos(double value, CallbackInfoReturnable<Float> cir) {
        if (FuyukiConfig.get().fastMath) {
            cir.setReturnValue(FastMath.cos((float) value));
        }
    }
    *///?} else {
    @Inject(method = "sin(F)F", at = @At("HEAD"), cancellable = true)
    private static void fuyuki$fastSin(float value, CallbackInfoReturnable<Float> cir) {
        if (FuyukiConfig.get().fastMath) {
            cir.setReturnValue(FastMath.sin(value));
        }
    }

    @Inject(method = "cos(F)F", at = @At("HEAD"), cancellable = true)
    private static void fuyuki$fastCos(float value, CallbackInfoReturnable<Float> cir) {
        if (FuyukiConfig.get().fastMath) {
            cir.setReturnValue(FastMath.cos(value));
        }
    }
    //?}

    @Inject(method = "atan2(DD)D", at = @At("HEAD"), cancellable = true)
    private static void fuyuki$fastAtan2(double y, double x, CallbackInfoReturnable<Double> cir) {
        if (FuyukiConfig.get().fastMath) {
            cir.setReturnValue(FastMath.atan2(y, x));
        }
    }
}
