package dev.fuyuki.client.mixin;

import dev.fuyuki.client.config.FuyukiConfig;
import dev.fuyuki.client.core.FrameMetrics;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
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
        FuyukiConfig cfg = FuyukiConfig.get();
        if (!cfg.blockEntityDistanceCull || cameraPos == null || blockEntity instanceof BeaconBlockEntity) {
            FrameMetrics.markBlockEntityDrawn();
            return;
        }

        BlockPos pos = blockEntity.getBlockPos();
        double dx = (pos.getX() + 0.5) - cameraPos.x;
        double dy = (pos.getY() + 0.5) - cameraPos.y;
        double dz = (pos.getZ() + 0.5) - cameraPos.z;
        double maxDist = cfg.blockEntityMaxDistance;

        if (dx * dx + dy * dy + dz * dz > maxDist * maxDist) {
            FrameMetrics.markBlockEntityCulled();
            cir.setReturnValue(null);
            return;
        }

        FrameMetrics.markBlockEntityDrawn();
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
        FuyukiConfig cfg = FuyukiConfig.get();
        if (!cfg.blockEntityDistanceCull || camera == null || blockEntity instanceof BeaconBlockEntity) {
            FrameMetrics.markBlockEntityDrawn();
            return;
        }

        Vec3 camPos = camera.getPosition();
        BlockPos pos = blockEntity.getBlockPos();
        double dx = (pos.getX() + 0.5) - camPos.x;
        double dy = (pos.getY() + 0.5) - camPos.y;
        double dz = (pos.getZ() + 0.5) - camPos.z;
        double maxDist = cfg.blockEntityMaxDistance;

        if (dx * dx + dy * dy + dz * dz > maxDist * maxDist) {
            FrameMetrics.markBlockEntityCulled();
            ci.cancel();
            return;
        }

        FrameMetrics.markBlockEntityDrawn();
    }
    //?}
}
