package dev.fuyuki.client.mixin;

import dev.fuyuki.client.core.TrashRules;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.core.particles.ParticleOptions;
//? if >=1.21.9 {
/*import net.minecraft.client.particle.ParticleGroup;
*///?} else {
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

    @Inject(method = "tick", at = @At("HEAD"))
    private void fuyuki$refreshParticleCount(CallbackInfo ci) {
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

    @Inject(method = "createParticle(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)Lnet/minecraft/client/particle/Particle;",
            at = @At("HEAD"), cancellable = true)
    private void fuyuki$filterParticle(
            ParticleOptions options, double x, double y, double z,
            double xd, double yd, double zd,
            CallbackInfoReturnable<Particle> cir
    ) {
        if (TrashRules.shouldDropParticle(options, fuyuki$activeCount)) {
            cir.setReturnValue(null);
            return;
        }
        fuyuki$activeCount++;
    }
}
