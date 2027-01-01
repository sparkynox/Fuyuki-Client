package dev.fuyuki.client.mixin;

import dev.fuyuki.client.config.FuyukiConfig;
import dev.fuyuki.client.core.Compat;
import dev.fuyuki.client.core.FrameMetrics;
import dev.fuyuki.client.core.OcclusionCuller;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
//? if >=1.21.9 {
/*import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
*///?} else {
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.MultiBufferSource;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//?}

@Mixin(BlockEntityRenderDispatcher.class)
public abstract class BlockEntityRenderDispatcherMixin {
    //? if >=1.21.9 {
    /*@Shadow
    private Vec3 cameraPos;

    @Inject(method = "tryExtractRenderState", at = @At("HEAD"), cancellable = true)
    private <E extends BlockEntity, S extends BlockEntityRenderState> void fuyuki$cullBlockEntity(
            E blockEntity, float partialTick, ModelFeatureRenderer.CrumblingOverlay crumblingOverlay,
            CallbackInfoReturnable<S> cir
    ) {
        if (fuyuki$shouldCull(blockEntity, cameraPos)) {
            cir.setReturnValue(null);
        }
    }
    *///?} else {
    @Shadow
    public Camera camera;

    @Inject(method = "render(Lnet/minecraft/world/level/block/entity/BlockEntity;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;)V",
            at = @At("HEAD"), cancellable = true)
    private <E extends BlockEntity> void fuyuki$cullBlockEntity(
            E blockEntity, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource,
            CallbackInfo ci
    ) {
        if (camera != null && fuyuki$shouldCull(blockEntity, camera.getPosition())) {
            ci.cancel();
        }
    }
    //?}

    @Unique
    private static boolean fuyuki$shouldCull(BlockEntity blockEntity, Vec3 camPos) {
        FuyukiConfig cfg = FuyukiConfig.get();
        if (camPos == null || blockEntity instanceof BeaconBlockEntity) {
            FrameMetrics.markBlockEntityDrawn();
            return false;
        }

        BlockPos pos = blockEntity.getBlockPos();
        if (cfg.blockEntityDistanceCull) {
            double dx = (pos.getX() + 0.5) - camPos.x;
            double dy = (pos.getY() + 0.5) - camPos.y;
            double dz = (pos.getZ() + 0.5) - camPos.z;
            double maxDist = dev.fuyuki.client.core.DynamicStabilizer.effectiveDistance(cfg.blockEntityMaxDistance);
            if (dx * dx + dy * dy + dz * dz > maxDist * maxDist) {
                FrameMetrics.markBlockEntityCulled();
                return true;
            }
        }

        if (cfg.occlusionCull && !Compat.entityCulling && OcclusionCuller.isBlockEntityHidden(pos, camPos)) {
            FrameMetrics.markBlockEntityOccluded();
            return true;
        }

        FrameMetrics.markBlockEntityDrawn();
        return false;
    }
}
