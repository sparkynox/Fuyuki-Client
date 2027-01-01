package dev.fuyuki.client.mixin;

import dev.fuyuki.client.config.FuyukiConfig;
import dev.fuyuki.client.core.LazyLunoEngine;
import net.minecraft.client.renderer.LightTexture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LightTexture.class)
public abstract class LightTextureMixin {
    @Unique
    private int fuyuki$lightSkipTick;
    @Unique
    private boolean fuyuki$prevFullBright;

    @Inject(method = "updateLightTexture", at = @At("HEAD"), cancellable = true)
    private void fuyuki$enterLightUpdate(float partialTick, CallbackInfo ci) {
        FuyukiConfig cfg = FuyukiConfig.get();
        if (cfg.fullBright != fuyuki$prevFullBright) {
            fuyuki$prevFullBright = cfg.fullBright;
            fuyuki$lightSkipTick = 0;
        } else if (cfg.throttleLightmap && cfg.fullBright && (fuyuki$lightSkipTick++ & 7) != 0) {
            ci.cancel();
            return;
        }
        LazyLunoEngine.inLightUpdate = true;
    }

    @Inject(method = "updateLightTexture", at = @At("RETURN"))
    private void fuyuki$exitLightUpdate(float partialTick, CallbackInfo ci) {
        LazyLunoEngine.inLightUpdate = false;
    }
}
