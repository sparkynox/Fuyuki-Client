package dev.fuyuki.client.core;

import dev.fuyuki.client.config.FuyukiConfig;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.ParticleTypes;

public final class TrashRules {
    private TrashRules() {}

    public static boolean shouldDropParticle(ParticleOptions options, int activeCount) {
        FuyukiConfig cfg = FuyukiConfig.get();
        int cap = DynamicStabilizer.effectiveParticleCap(cfg.maxParticles);
        if (cap <= 0 || activeCount >= cap) {
            return true;
        }

        ParticleType<?> type = options.getType();

        if (cfg.dropWeatherParticles && (
                type == ParticleTypes.RAIN
                || type == ParticleTypes.SPLASH
                || type == ParticleTypes.DRIPPING_WATER
                || type == ParticleTypes.FALLING_WATER
        )) {
            return true;
        }

        if (cfg.dropSmokeParticles && (
                type == ParticleTypes.SMOKE
                || type == ParticleTypes.LARGE_SMOKE
                || type == ParticleTypes.CAMPFIRE_COSY_SMOKE
                || type == ParticleTypes.CAMPFIRE_SIGNAL_SMOKE
                || type == ParticleTypes.WHITE_SMOKE
                || type == ParticleTypes.CLOUD
        )) {
            return true;
        }

        if (cfg.dropExplosionParticles && (
                type == ParticleTypes.EXPLOSION
                || type == ParticleTypes.EXPLOSION_EMITTER
                || type == ParticleTypes.POOF
        )) {
            return true;
        }

        if (cfg.dropBreakParticles && (
                type == ParticleTypes.BLOCK
                || type == ParticleTypes.ITEM
                || type == ParticleTypes.DUST_PILLAR
                || type == ParticleTypes.FALLING_DUST
        )) {
            return true;
        }

        if (cfg.dropAmbientParticles && (
                type == ParticleTypes.ENTITY_EFFECT
                || type == ParticleTypes.PORTAL
                || type == ParticleTypes.REVERSE_PORTAL
                || type == ParticleTypes.ENCHANT
                || type == ParticleTypes.MYCELIUM
                || type == ParticleTypes.ASH
                || type == ParticleTypes.WHITE_ASH
                || type == ParticleTypes.WARPED_SPORE
                || type == ParticleTypes.CRIMSON_SPORE
                || type == ParticleTypes.SPORE_BLOSSOM_AIR
                || type == ParticleTypes.UNDERWATER
                || type == ParticleTypes.BUBBLE
                || type == ParticleTypes.CHERRY_LEAVES
                || type == ParticleTypes.DRIPPING_LAVA
                || type == ParticleTypes.FALLING_LAVA
                || type == ParticleTypes.NOTE
        )) {
            return true;
        }

        return false;
    }
}
