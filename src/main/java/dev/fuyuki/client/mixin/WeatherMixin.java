package dev.fuyuki.client.mixin;

import dev.fuyuki.client.config.FuyukiConfig;
//? if >=1.21.2 {
/*import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.WeatherEffectRenderer;
import net.minecraft.server.level.ParticleStatus;
//? if >=1.21.9 {
import net.minecraft.client.renderer.state.WeatherRenderState;
//?}
//? if >=1.21.4 {
import net.minecraft.client.renderer.MultiBufferSource;
//?} else {
import net.minecraft.client.renderer.LightTexture;
//?}
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
*///?} else {
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
//?}
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if >=1.21.2 {
/*@Mixin(WeatherEffectRenderer.class)
public abstract class WeatherMixin {
    //? if >=1.21.9 {
    @Inject(method = "render(Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/client/renderer/state/WeatherRenderState;)V",
            at = @At("HEAD"), cancellable = true)
    private void fuyuki$hideWeather(MultiBufferSource buf, Vec3 cam, WeatherRenderState state, CallbackInfo ci) {
        if (FuyukiConfig.get().disableWeatherRender) ci.cancel();
    }
    //?} else if >=1.21.4 {
    @Inject(method = "render(Lnet/minecraft/world/level/Level;Lnet/minecraft/client/renderer/MultiBufferSource;IFLnet/minecraft/world/phys/Vec3;)V",
            at = @At("HEAD"), cancellable = true)
    private void fuyuki$hideWeather(Level level, MultiBufferSource buf, int ticks, float partialTick, Vec3 cam, CallbackInfo ci) {
        if (FuyukiConfig.get().disableWeatherRender) ci.cancel();
    }
    //?} else {
    @Inject(method = "render(Lnet/minecraft/world/level/Level;Lnet/minecraft/client/renderer/LightTexture;IFLnet/minecraft/world/phys/Vec3;)V",
            at = @At("HEAD"), cancellable = true)
    private void fuyuki$hideWeather(Level level, LightTexture light, int ticks, float partialTick, Vec3 cam, CallbackInfo ci) {
        if (FuyukiConfig.get().disableWeatherRender) ci.cancel();
    }
    //?}

    //? if >=1.21.11 {
    @Inject(method = "tickRainParticles", at = @At("HEAD"), cancellable = true)
    private void fuyuki$skipRainTick(ClientLevel level, Camera camera, int ticks, ParticleStatus status, int radius, CallbackInfo ci) {
        FuyukiConfig cfg = FuyukiConfig.get();
        if (cfg.disableWeatherRender || cfg.dropWeatherParticles || cfg.disableParticles) ci.cancel();
    }
    //?} else {
    @Inject(method = "tickRainParticles", at = @At("HEAD"), cancellable = true)
    private void fuyuki$skipRainTick(ClientLevel level, Camera camera, int ticks, ParticleStatus status, CallbackInfo ci) {
        FuyukiConfig cfg = FuyukiConfig.get();
        if (cfg.disableWeatherRender || cfg.dropWeatherParticles || cfg.disableParticles) ci.cancel();
    }
    //?}
}
*///?} else {
@Mixin(LevelRenderer.class)
public abstract class WeatherMixin {
    @Inject(method = "renderSnowAndRain", at = @At("HEAD"), cancellable = true)
    private void fuyuki$hideWeather(
            LightTexture lightTexture, float partialTick, double camX, double camY, double camZ,
            CallbackInfo ci
    ) {
        if (FuyukiConfig.get().disableWeatherRender) ci.cancel();
    }

    @Inject(method = "tickRain", at = @At("HEAD"), cancellable = true)
    private void fuyuki$skipRainTick(Camera camera, CallbackInfo ci) {
        FuyukiConfig cfg = FuyukiConfig.get();
        if (cfg.disableWeatherRender || cfg.dropWeatherParticles || cfg.disableParticles) ci.cancel();
    }
}
//?}
