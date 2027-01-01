package dev.fuyuki.client.mixin;

import dev.fuyuki.client.core.FrameMetrics;
import dev.fuyuki.client.core.VideoBoost;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Inject(method = "runTick", at = @At("HEAD"))
    private void fuyuki$onFrameStart(boolean renderLevel, CallbackInfo ci) {
        VideoBoost.onClientReady();
        FrameMetrics.recordFrameStart();
    }
}
