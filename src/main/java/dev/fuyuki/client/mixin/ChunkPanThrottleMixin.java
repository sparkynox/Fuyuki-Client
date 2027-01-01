package dev.fuyuki.client.mixin;

import dev.fuyuki.client.core.LazyLunoEngine;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.LevelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public abstract class ChunkPanThrottleMixin {
    @Inject(method = "compileSections", at = @At("HEAD"), cancellable = true)
    private void fuyuki$throttlePanCompiles(Camera camera, CallbackInfo ci) {
        if (LazyLunoEngine.shouldSkipCompile(camera)) {
            ci.cancel();
        }
    }
}
