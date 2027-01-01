package dev.fuyuki.client.core;

import dev.fuyuki.client.config.FuyukiConfig;

/**
 * Smoothly tightens optional visual budgets during heavy frame spikes (camera turns / hubs)
 * and relaxes them back to 1.0 as soon as frametimes recover.
 */
public final class DynamicStabilizer {
    private static double scale = 1.0;

    private DynamicStabilizer() {}

    public static void update(double frameMs) {
        if (!FuyukiConfig.get().dynamicStabilizer) {
            scale = 1.0;
            return;
        }
        // Target steady ~60+ FPS (<16.6ms). Tighten gently under pressure, recover smoothly.
        double target = 1.0;
        if (frameMs > 30.0) {
            target = 0.55;
        } else if (frameMs > 22.0) {
            target = 0.70;
        } else if (frameMs > 16.5) {
            target = 0.85;
        }
        double rate = target < scale ? 0.20 : 0.04;
        scale += (target - scale) * rate;
    }

    public static double distanceScale() {
        return scale;
    }

    public static int effectiveDistance(int base) {
        if (!FuyukiConfig.get().dynamicStabilizer) return base;
        return Math.max(8, (int) Math.round(base * scale));
    }

    public static int effectiveParticleCap(int base) {
        if (!FuyukiConfig.get().dynamicStabilizer || base <= 0) return base;
        return Math.max(20, (int) Math.round(base * scale));
    }
}
