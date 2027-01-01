package dev.fuyuki.client.mixin;

import dev.fuyuki.client.config.FuyukiConfig;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderer.class)
public abstract class NameTagCullMixin {
    //? if >=1.21.2 {
    /*@Inject(method = "shouldShowName", at = @At("HEAD"), cancellable = true)
    private void fuyuki$cullNameTag(Entity entity, double distanceToCameraSq, CallbackInfoReturnable<Boolean> cir) {
        FuyukiConfig cfg = FuyukiConfig.get();
        if (!cfg.nameTagCull) return;
        double maxDist = cfg.nameTagMaxDistance;
        if (distanceToCameraSq > maxDist * maxDist) {
            cir.setReturnValue(false);
        }
    }
    *///?} else {
    @Inject(method = "shouldShowName", at = @At("HEAD"), cancellable = true)
    private void fuyuki$cullNameTag(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        FuyukiConfig cfg = FuyukiConfig.get();
        if (!cfg.nameTagCull) return;
        Camera camera = Minecraft.getInstance().gameRenderer.getMainCamera();
        Vec3 cam = camera.getPosition();
        double dx = entity.getX() - cam.x;
        double dy = entity.getY() - cam.y;
        double dz = entity.getZ() - cam.z;
        double maxDist = cfg.nameTagMaxDistance;
        if (dx * dx + dy * dy + dz * dz > maxDist * maxDist) {
            cir.setReturnValue(false);
        }
    }
    //?}
}
