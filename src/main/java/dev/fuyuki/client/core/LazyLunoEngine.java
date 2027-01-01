package dev.fuyuki.client.core;

import dev.fuyuki.client.config.FuyukiConfig;
import net.minecraft.client.Camera;
import net.minecraft.world.phys.Vec3;

/**
 * LazyLuno Chunk Render Engine (original MIT scheduling & pacing layer).
 * Skips redundant touch-jitter graph rebuilds and caps pan compile/upload skips at 1 frame
 * so block updates stay responsive on mobile launchers.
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

    public static int savedStalls;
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
        panning = rotDelta > 1.2F || moveSq > 0.02;
        store(yaw, pitch, pos);
    }

    public static boolean shouldSkipGraphUpdate(boolean smartUpdate) {
        if (!FuyukiConfig.get().lazyLunoEngine || Compat.sodium) {
            graphSkipStreak = 0;
            return false;
        }
        if (smartUpdate && microJitter && graphSkipStreak < 1) {
            graphSkipStreak++;
            savedStalls++;
            return true;
        }
        graphSkipStreak = 0;
        return false;
    }

    public static boolean shouldSkipCompile(Camera camera) {
        if (!FuyukiConfig.get().lazyLunoEngine || Compat.sodium) {
            compileSkipStreak = 0;
            return false;
        }
        updateCamera(camera);
        // Never skip more than 1 frame so block placement/breaking feels snappy.
        if (panning && FrameMetrics.smoothedFrameMs() > 9.0 && compileSkipStreak < 1) {
            compileSkipStreak++;
            savedStalls++;
            return true;
        }
        compileSkipStreak = 0;
        return false;
    }

    public static boolean shouldSkipUploadBurst() {
        if (!FuyukiConfig.get().lazyLunoEngine || Compat.sodium) {
            uploadSkipStreak = 0;
            return false;
        }
        if (panning && FrameMetrics.smoothedFrameMs() > 9.0 && uploadSkipStreak < 1) {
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
