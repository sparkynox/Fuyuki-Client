package dev.fuyuki.client.mixin;

import dev.fuyuki.client.core.TrashRules;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.particles.ParticleOptions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ParticleEngine.class)
public abstract class ParticleEngineMixin {
    @Shadow
    public abstract String countParticles();

    @Inject(method = "createParticle(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)Lnet/minecraft/client/particle/Particle;",
            at = @At("HEAD"), cancellable = true)
    private void fuyuki$filterParticle(
            ParticleOptions options, double x, double y, double z,
            double xd, double yd, double zd,
            CallbackInfoReturnable<Particle> cir
    ) {
        int active = fuyuki$fastCount();
        if (TrashRules.shouldDropParticle(options, active)) {
            cir.setReturnValue(null);
        }
    }

    private int fuyuki$fastCount() {
        try {
            return Integer.parseInt(countParticles());
        } catch (NumberFormatException ignored) {
            return 0;
        }
    }
}
