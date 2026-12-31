package dev.fuyuki.client.mixin;

import dev.fuyuki.client.config.FuyukiConfig;
//? if >=1.21.2 {
/*import net.minecraft.client.CloudStatus;
import net.minecraft.client.renderer.CloudRenderer;
import net.minecraft.world.phys.Vec3;
//? if <1.21.5 {
import org.joml.Matrix4f;
//?}
*///?} else {
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.LevelRenderer;
import org.joml.Matrix4f;
//?}
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if >=1.21.2 {
/*@Mixin(CloudRenderer.class)
public abstract class CloudsMixin {
    //? if >=1.21.11 {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void fuyuki$hideClouds(int color, CloudStatus status, float height, Vec3 cam, long ticks, float partialTick, CallbackInfo ci) {
        if (FuyukiConfig.get().disableClouds) ci.cancel();
    }
    //?} else if >=1.21.5 {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void fuyuki$hideClouds(int color, CloudStatus status, float height, Vec3 cam, float ticks, CallbackInfo ci) {
        if (FuyukiConfig.get().disableClouds) ci.cancel();
    }
    //?} else {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void fuyuki$hideClouds(int color, CloudStatus status, float height, Matrix4f frustum, Matrix4f proj, Vec3 cam, float ticks, CallbackInfo ci) {
        if (FuyukiConfig.get().disableClouds) ci.cancel();
    }
    //?}
}
*///?} else {
@Mixin(LevelRenderer.class)
public abstract class CloudsMixin {
    @Inject(method = "renderClouds", at = @At("HEAD"), cancellable = true)
    private void fuyuki$hideClouds(
            PoseStack poseStack, Matrix4f frustumMatrix, Matrix4f projectionMatrix,
            float partialTick, double camX, double camY, double camZ,
            CallbackInfo ci
    ) {
        if (FuyukiConfig.get().disableClouds) ci.cancel();
    }
}
//?}
