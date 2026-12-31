package dev.fuyuki.client.mixin;

import dev.fuyuki.client.config.FuyukiConfig;
//? if >=1.21.2 {
/*import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SkyRenderer;
//? if >=1.21.11 {
import net.minecraft.world.level.MoonPhase;
//?} else if >=1.21.9 {
//?} else if >=1.21.4 {
import net.minecraft.client.renderer.MultiBufferSource;
//?} else {
import com.mojang.blaze3d.vertex.Tesselator;
//?}
//? if >=1.21.4 && <1.21.6 {
import net.minecraft.client.renderer.FogParameters;
//?}
//? if >=1.21.2 && <1.21.4 {
import net.minecraft.client.renderer.FogParameters;
//?}
*///?} else {
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.LevelRenderer;
import org.joml.Matrix4f;
//?}
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if >=1.21.2 {
/*@Mixin(SkyRenderer.class)
public abstract class SkyMixin {
    //? if >=1.21.11 {
    @Inject(method = "renderSunMoonAndStars", at = @At("HEAD"), cancellable = true)
    private void fuyuki$hideSkyExtras(PoseStack poseStack, float sunAngle, float moonAngle, float starAngle, MoonPhase phase, float rain, float starBrightness, CallbackInfo ci) {
        if (FuyukiConfig.get().disableSkyExtras) ci.cancel();
    }
    //?} else if >=1.21.9 {
    @Inject(method = "renderSunMoonAndStars", at = @At("HEAD"), cancellable = true)
    private void fuyuki$hideSkyExtras(PoseStack poseStack, float timeOfDay, int moonPhase, float rain, float starBrightness, CallbackInfo ci) {
        if (FuyukiConfig.get().disableSkyExtras) ci.cancel();
    }
    //?} else if >=1.21.6 {
    @Inject(method = "renderSunMoonAndStars", at = @At("HEAD"), cancellable = true)
    private void fuyuki$hideSkyExtras(PoseStack poseStack, MultiBufferSource.BufferSource buf, float timeOfDay, int moonPhase, float rain, float starBrightness, CallbackInfo ci) {
        if (FuyukiConfig.get().disableSkyExtras) ci.cancel();
    }
    //?} else if >=1.21.4 {
    @Inject(method = "renderSunMoonAndStars", at = @At("HEAD"), cancellable = true)
    private void fuyuki$hideSkyExtras(PoseStack poseStack, MultiBufferSource.BufferSource buf, float timeOfDay, int moonPhase, float rain, float starBrightness, FogParameters fog, CallbackInfo ci) {
        if (FuyukiConfig.get().disableSkyExtras) ci.cancel();
    }
    //?} else {
    @Inject(method = "renderSunMoonAndStars", at = @At("HEAD"), cancellable = true)
    private void fuyuki$hideSkyExtras(PoseStack poseStack, Tesselator tesselator, float timeOfDay, int moonPhase, float rain, float starBrightness, FogParameters fog, CallbackInfo ci) {
        if (FuyukiConfig.get().disableSkyExtras) ci.cancel();
    }
    //?}
}
*///?} else {
@Mixin(LevelRenderer.class)
public abstract class SkyMixin {
    @Inject(method = "renderSky", at = @At("HEAD"), cancellable = true)
    private void fuyuki$hideSkyExtras(
            Matrix4f frustumMatrix, Matrix4f projectionMatrix, float partialTick,
            Camera camera, boolean isFoggy, Runnable skyFogSetup,
            CallbackInfo ci
    ) {
        if (FuyukiConfig.get().disableSkyExtras) ci.cancel();
    }
}
//?}
