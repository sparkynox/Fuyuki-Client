package dev.fuyuki.client.mixin;

import dev.fuyuki.client.config.FuyukiConfig;
import dev.fuyuki.client.core.FrameMetrics;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Throttles chunk-section compilation bursts during rapid camera rotation or frame spikes
 * so Pojav/GL4ES and low-end PCs stay smooth instead of stalling on every turn.
 */
@Mixin(LevelRenderer.class)
public abstract class ChunkPanThrottleMixin {
    @Unique
    private float fuyuki$lastYaw;
    @Unique
    private float fuyuki$lastPitch;
    @Unique
    private double fuyuki$lastX;
    @Unique
    private double fuyuki$lastY;
    @Unique
    private double fuyuki$lastZ;
    @Unique
    private boolean fuyuki$hasPrev;
    @Unique
    private int fuyuki$skipStreak;

    @Inject(method = "compileSections", at = @At("HEAD"), cancellable = true)
    private void fuyuki$throttlePanCompiles(Camera camera, CallbackInfo ci) {
        if (!FuyukiConfig.get().chunkPanThrottle) {
            fuyuki$skipStreak = 0;
            return;
        }

        //? if >=1.21.11 {
        /*float yaw = camera.yRot();
        float pitch = camera.xRot();
        Vec3 pos = camera.position();
        *///?} else {
        float yaw = camera.getYRot();
        float pitch = camera.getXRot();
        Vec3 pos = camera.getPosition();
        //?}

        if (!fuyuki$hasPrev) {
            fuyuki$hasPrev = true;
            fuyuki$store(yaw, pitch, pos);
            return;
        }

        float dYaw = Math.abs(yaw - fuyuki$lastYaw);
        if (dYaw > 180.0F) dYaw = 360.0F - dYaw;
        float dPitch = Math.abs(pitch - fuyuki$lastPitch);
        double dx = pos.x - fuyuki$lastX;
        double dy = pos.y - fuyuki$lastY;
        double dz = pos.z - fuyuki$lastZ;
        double moveSq = dx * dx + dy * dy + dz * dz;
        fuyuki$store(yaw, pitch, pos);

        boolean fastPan = (dYaw + dPitch) > 1.8F;
        boolean heavyFrame = FrameMetrics.smoothedFrameMs() > 14.0;

        // Never starve chunk updates for more than 2 frames in a row.
        int maxSkip = (fastPan && heavyFrame) ? 2 : (fastPan || (moveSq > 0.02 && heavyFrame) ? 1 : 0);
        if (maxSkip > 0 && fuyuki$skipStreak < maxSkip) {
            fuyuki$skipStreak++;
            ci.cancel();
            return;
        }
        fuyuki$skipStreak = 0;
    }

    @Unique
    private void fuyuki$store(float yaw, float pitch, Vec3 pos) {
        fuyuki$lastYaw = yaw;
        fuyuki$lastPitch = pitch;
        fuyuki$lastX = pos.x;
        fuyuki$lastY = pos.y;
        fuyuki$lastZ = pos.z;
    }
}
