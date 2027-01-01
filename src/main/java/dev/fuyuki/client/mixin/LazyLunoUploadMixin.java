package dev.fuyuki.client.mixin;

import dev.fuyuki.client.core.LazyLunoEngine;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SectionRenderDispatcher.class)
public abstract class LazyLunoUploadMixin {
    @Inject(method = "uploadAllPendingUploads", at = @At("HEAD"), cancellable = true)
    private void fuyuki$paceUploads(CallbackInfo ci) {
        if (LazyLunoEngine.shouldSkipUploadBurst()) {
            ci.cancel();
        }
    }
}
