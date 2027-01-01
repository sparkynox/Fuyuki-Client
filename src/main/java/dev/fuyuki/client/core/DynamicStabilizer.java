package dev.fuyuki.client.core;

import dev.fuyuki.client.config.FuyukiConfig;

/**
 * Relative spike-based stabilizer: tracks the device's own baseline frametime
 * so steady 30 FPS phones stay at 1.0 instead of getting permanently shrunk.
 */
public final class DynamicStabilizer {
    private static double baselineMs = 16.6;
    private static double scale = 1.0;

    private DynamicStabilizer() {}

    public static void update(double frameMs) {
        if (!FuyukiConfig.get().dynamicStabilizer) {
            scale = 1.0;
            return;
        }

        // Adapt baseline slowly so steady low-FPS phones become their own normal.
        if (frameMs > 0.5 && frameMs < 100.0) {
            double bRate = frameMs < baselineMs ? 0.03 : 0.008;
            baselineMs += (frameMs - baselineMs) * bRate;
        }

        double spikeThreshold = Math.max(20.0, baselineMs * 1.45);
        double target = 1.0;
        if (frameMs > spikeThreshold * 1.4) {
            target = 0.72;
        } else if (frameMs > spikeThreshold) {
            target = 0.85;
        }
        double rate = target < scale ? 0.18 : 0.04;
        scale += (target - scale) * rate;
    }

    public static int effectiveDistance(int base) {
        if (!FuyukiConfig.get().dynamicStabilizer) return base;
        return Math.max(8, (int) Math.round(base * scale));
    }

    public static int effectiveParticleCap(int base) {
        if (!FuyukiConfig.get().dynamicStabilizer || base <= 0) return base;
        return Math.max(24, (int) Math.round(base * scale));
    }
}
