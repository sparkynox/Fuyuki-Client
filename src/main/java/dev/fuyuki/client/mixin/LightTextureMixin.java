package dev.fuyuki.client.mixin;

import dev.fuyuki.client.core.LazyLunoEngine;
import net.minecraft.client.renderer.LightTexture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LightTexture.class)
public abstract class LightTextureMixin {
    @Inject(method = "updateLightTexture", at = @At("HEAD"))
    private void fuyuki$enterLightUpdate(float partialTick, CallbackInfo ci) {
        LazyLunoEngine.inLightUpdate = true;
    }

    @Inject(method = "updateLightTexture", at = @At("RETURN"))
    private void fuyuki$exitLightUpdate(float partialTick, CallbackInfo ci) {
        LazyLunoEngine.inLightUpdate = false;
    }
}
