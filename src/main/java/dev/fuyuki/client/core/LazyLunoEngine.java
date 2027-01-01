package dev.fuyuki.client.core;

import dev.fuyuki.client.config.FuyukiConfig;
import net.minecraft.client.Camera;
import net.minecraft.world.phys.Vec3;

/**
 * LazyLuno Chunk Render Engine (original MIT scheduling & pacing layer).
 *
 * Reduces camera-rotation stutter on Pojav/MojoLauncher and low-end PCs by:
 * 1) suppressing redundant SectionOcclusionGraph rebuilds on sub-degree touch jitter,
 * 2) pacing chunk compile bursts while the camera is actively panning or under load, and
 * 3) spreading GPU buffer uploads across frames without ever starving chunk updates.
 */
public final class LazyLunoEngine {
    private static float lastYaw;
    private static float lastPitch;
    private static double lastX;
    private static double lastY;
    private static double lastZ;
    private static boolean hasPrev;

    private static boolean panning;
    private static boolean microJitter;
    private static int compileSkipStreak;
    private static int uploadSkipStreak;
    private static int graphSkipStreak;

    // Lightweight counter visible in the Fuyuki glass header.
    public static int savedStalls;

    // Flag scoped to LightTexture.updateLightTexture so Fullbright never breaks option sliders.
    public static boolean inLightUpdate;

    private LazyLunoEngine() {}

    public static void updateCamera(Camera camera) {
        //? if >=1.21.11 {
        /*float yaw = camera.yRot();
        float pitch = camera.xRot();
        Vec3 pos = camera.position();
        *///?} else {
        float yaw = camera.getYRot();
        float pitch = camera.getXRot();
        Vec3 pos = camera.getPosition();
        //?}

        if (!hasPrev) {
            hasPrev = true;
            store(yaw, pitch, pos);
            panning = false;
            microJitter = false;
            return;
        }

        float dYaw = Math.abs(yaw - lastYaw);
        if (dYaw > 180.0F) dYaw = 360.0F - dYaw;
        float dPitch = Math.abs(pitch - lastPitch);
        float rotDelta = dYaw + dPitch;

        double dx = pos.x - lastX;
        double dy = pos.y - lastY;
        double dz = pos.z - lastZ;
        double moveSq = dx * dx + dy * dy + dz * dz;

        microJitter = rotDelta > 0.0001F && rotDelta < 0.35F && moveSq < 0.0025;
        panning = rotDelta > 1.0F || moveSq > 0.015;
        store(yaw, pitch, pos);
    }

    public static boolean shouldSkipGraphUpdate(boolean smartUpdate) {
        FuyukiConfig cfg = FuyukiConfig.get();
        if (!cfg.lazyLunoEngine) {
            graphSkipStreak = 0;
            return false;
        }
        // Only skip pure touch-jitter updates when smart occlusion is active and never starve updates.
        if (smartUpdate && microJitter && graphSkipStreak < 2) {
            graphSkipStreak++;
            savedStalls++;
            return true;
        }
        if (panning && FrameMetrics.smoothedFrameMs() > 10.0 && graphSkipStreak < 1) {
            graphSkipStreak++;
            savedStalls++;
            return true;
        }
        graphSkipStreak = 0;
        return false;
    }

    public static boolean shouldSkipCompile(Camera camera) {
        FuyukiConfig cfg = FuyukiConfig.get();
        if (!cfg.lazyLunoEngine && !cfg.chunkPanThrottle) {
            compileSkipStreak = 0;
            return false;
        }
        updateCamera(camera);

        double ms = FrameMetrics.smoothedFrameMs();
        int maxSkip = (panning && ms > 12.0) ? 3 : (panning && ms > 6.5 ? 2 : (panning ? 1 : 0));
        if (maxSkip > 0 && compileSkipStreak < maxSkip) {
            compileSkipStreak++;
            savedStalls++;
            return true;
        }
        compileSkipStreak = 0;
        return false;
    }

    public static boolean shouldSkipUploadBurst() {
        FuyukiConfig cfg = FuyukiConfig.get();
        if (!cfg.lazyLunoEngine) {
            uploadSkipStreak = 0;
            return false;
        }
        if (panning && FrameMetrics.smoothedFrameMs() > 8.0 && uploadSkipStreak < 1) {
            uploadSkipStreak++;
            savedStalls++;
            return true;
        }
        uploadSkipStreak = 0;
        return false;
    }

    public static void resetCounters() {
        savedStalls = 0;
    }

    private static void store(float yaw, float pitch, Vec3 pos) {
        lastYaw = yaw;
        lastPitch = pitch;
        lastX = pos.x;
        lastY = pos.y;
        lastZ = pos.z;
    }
}
