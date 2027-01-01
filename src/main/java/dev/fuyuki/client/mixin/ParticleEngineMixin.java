package dev.fuyuki.client.mixin;

import dev.fuyuki.client.config.FuyukiConfig;
import dev.fuyuki.client.core.DynamicStabilizer;
import dev.fuyuki.client.core.TrashRules;
import net.minecraft.client.Camera;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.TerrainParticle;
import net.minecraft.core.particles.ParticleOptions;
//? if >=1.21.9 {
/*import net.minecraft.client.particle.ParticleGroup;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.state.ParticlesRenderState;
*///?} else if >=1.21.4 {
/*import net.minecraft.client.renderer.MultiBufferSource;
import java.util.Queue;
*///?} else {
import net.minecraft.client.renderer.LightTexture;
import java.util.Queue;
//?}
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Map;

@Mixin(ParticleEngine.class)
public abstract class ParticleEngineMixin {
    //? if >=1.21.9 {
    /*@Shadow
    @Final
    private Map<ParticleRenderType, ParticleGroup<?>> particles;
    *///?} else {
    @Shadow
    @Final
    private Map<ParticleRenderType, Queue<Particle>> particles;
    //?}

    @Unique
    private int fuyuki$activeCount;

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void fuyuki$tickOrSkipParticles(CallbackInfo ci) {
        if (FuyukiConfig.get().disableParticles) {
            fuyuki$activeCount = 0;
            ci.cancel();
            return;
        }
        int total = 0;
        //? if >=1.21.9 {
        /*for (ParticleGroup<?> group : particles.values()) {
            total += group.size();
        }
        *///?} else {
        for (Queue<Particle> queue : particles.values()) {
            total += queue.size();
        }
        //?}
        fuyuki$activeCount = total;
    }

    //? if >=1.21.9 {
    /*@Inject(method = "extract", at = @At("HEAD"), cancellable = true)
    private void fuyuki$skipParticleExtract(
            ParticlesRenderState state, Frustum frustum, Camera camera, float partialTick, CallbackInfo ci
    ) {
        if (FuyukiConfig.get().disableParticles) {
            ci.cancel();
        }
    }
    *///?} else if >=1.21.4 {
    /*@Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void fuyuki$skipParticleRender(
            Camera camera, float partialTick, MultiBufferSource.BufferSource buf, CallbackInfo ci
    ) {
        if (FuyukiConfig.get().disableParticles) {
            ci.cancel();
        }
    }
    *///?} else {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void fuyuki$skipParticleRender(
            LightTexture lightTexture, Camera camera, float partialTick, CallbackInfo ci
    ) {
        if (FuyukiConfig.get().disableParticles) {
            ci.cancel();
        }
    }
    //?}

    @Inject(method = "add", at = @At("HEAD"), cancellable = true)
    private void fuyuki$capAndFilterDirectAdd(Particle particle, CallbackInfo ci) {
        FuyukiConfig cfg = FuyukiConfig.get();
        if (cfg.disableParticles) {
            ci.cancel();
            return;
        }
        if (cfg.dropBreakParticles && particle instanceof TerrainParticle) {
            ci.cancel();
            return;
        }
        int cap = DynamicStabilizer.effectiveParticleCap(cfg.maxParticles);
        if (cap <= 0 || fuyuki$activeCount >= cap) {
            ci.cancel();
            return;
        }
        fuyuki$activeCount++;
    }

    @Inject(method = "createParticle(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)Lnet/minecraft/client/particle/Particle;",
            at = @At("HEAD"), cancellable = true)
    private void fuyuki$filterParticle(
            ParticleOptions options, double x, double y, double z,
            double xd, double yd, double zd,
            CallbackInfoReturnable<Particle> cir
    ) {
        if (FuyukiConfig.get().disableParticles || TrashRules.shouldDropParticle(options, fuyuki$activeCount)) {
            cir.setReturnValue(null);
        }
    }
}
