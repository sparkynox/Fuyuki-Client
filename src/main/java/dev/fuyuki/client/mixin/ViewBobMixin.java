package dev.fuyuki.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.fuyuki.client.config.FuyukiConfig;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public abstract class ViewBobMixin {
    @Inject(method = "bobView", at = @At("HEAD"), cancellable = true)
    private void fuyuki$skipViewBob(PoseStack poseStack, float partialTick, CallbackInfo ci) {
        if (FuyukiConfig.get().disableViewBob) {
            ci.cancel();
        }
    }
}
