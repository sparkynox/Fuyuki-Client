package dev.fuyuki.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.fuyuki.client.config.FuyukiConfig;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
//? if >=1.21.9 {
/*import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.AbstractSignRenderer;
import net.minecraft.client.renderer.blockentity.state.SignRenderState;
*///?} else if >=1.21.4 {
/*import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.AbstractSignRenderer;
import net.minecraft.world.level.block.entity.SignText;
*///?} else {
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.SignRenderer;
import net.minecraft.world.level.block.entity.SignText;
//?}
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if >=1.21.4 {
/*@Mixin(AbstractSignRenderer.class)
*///?} else {
@Mixin(SignRenderer.class)
//?}
public abstract class SignTextCullMixin {
    //? if >=1.21.9 {
    /*@Inject(method = "submitSignText", at = @At("HEAD"), cancellable = true)
    private void fuyuki$cullSignText(
            SignRenderState state, PoseStack poseStack, SubmitNodeCollector collector, boolean front,
            CallbackInfo ci
    ) {
        if (fuyuki$tooFar(state.blockPos)) {
            ci.cancel();
        }
    }
    *///?} else {
    @Inject(method = "renderSignText", at = @At("HEAD"), cancellable = true)
    private void fuyuki$cullSignText(
            BlockPos pos, SignText text, PoseStack poseStack, MultiBufferSource buf,
            int light, int textLineHeight, int maxWidth, boolean front,
            CallbackInfo ci
    ) {
        if (fuyuki$tooFar(pos)) {
            ci.cancel();
        }
    }
    //?}

    @Unique
    private static boolean fuyuki$tooFar(BlockPos pos) {
        FuyukiConfig cfg = FuyukiConfig.get();
        if (!cfg.signTextCull || pos == null) return false;
        Camera camera = Minecraft.getInstance().gameRenderer.getMainCamera();
        //? if >=1.21.11 {
        /*Vec3 cam = camera.position();
        *///?} else {
        Vec3 cam = camera.getPosition();
        //?}
        double dx = (pos.getX() + 0.5) - cam.x;
        double dy = (pos.getY() + 0.5) - cam.y;
        double dz = (pos.getZ() + 0.5) - cam.z;
        double maxDist = cfg.signTextMaxDistance;
        return dx * dx + dy * dy + dz * dz > maxDist * maxDist;
    }
}
