package dev.fuyuki.client.mixin;

import dev.fuyuki.client.config.FuyukiConfig;
import dev.fuyuki.client.core.DynamicStabilizer;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.blockentity.EnchantTableRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.EnchantingTableBlockEntity;
import net.minecraft.world.phys.Vec3;
//? if >=1.21.9 {
/*import net.minecraft.client.renderer.blockentity.state.EnchantTableRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
*///?} else {
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
//?}
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EnchantTableRenderer.class)
public abstract class EnchantTableCullMixin {
    //? if >=1.21.9 {
    /*@Inject(method = "extractRenderState(Lnet/minecraft/world/level/block/entity/EnchantingTableBlockEntity;Lnet/minecraft/client/renderer/blockentity/state/EnchantTableRenderState;FLnet/minecraft/world/phys/Vec3;Lnet/minecraft/client/renderer/feature/ModelFeatureRenderer$CrumblingOverlay;)V",
            at = @At("HEAD"), cancellable = true)
    private void fuyuki$cullBook(
            EnchantingTableBlockEntity table, EnchantTableRenderState state, float partialTick,
            Vec3 camPos, ModelFeatureRenderer.CrumblingOverlay overlay, CallbackInfo ci
    ) {
        if (fuyuki$tooFar(table.getBlockPos(), camPos)) ci.cancel();
    }
    *///?} else if >=1.21.5 {
    /*@Inject(method = "render(Lnet/minecraft/world/level/block/entity/EnchantingTableBlockEntity;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;IILnet/minecraft/world/phys/Vec3;)V",
            at = @At("HEAD"), cancellable = true)
    private void fuyuki$cullBook(
            EnchantingTableBlockEntity table, float partialTick, PoseStack poseStack,
            MultiBufferSource buf, int light, int overlay, Vec3 camPos, CallbackInfo ci
    ) {
        if (fuyuki$tooFar(table.getBlockPos(), camPos)) ci.cancel();
    }
    *///?} else {
    @Inject(method = "render(Lnet/minecraft/world/level/block/entity/EnchantingTableBlockEntity;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V",
            at = @At("HEAD"), cancellable = true)
    private void fuyuki$cullBook(
            EnchantingTableBlockEntity table, float partialTick, PoseStack poseStack,
            MultiBufferSource buf, int light, int overlay, CallbackInfo ci
    ) {
        Camera cam = Minecraft.getInstance().gameRenderer.getMainCamera();
        if (fuyuki$tooFar(table.getBlockPos(), cam.getPosition())) ci.cancel();
    }
    //?}

    @Unique
    private static boolean fuyuki$tooFar(BlockPos pos, Vec3 cam) {
        FuyukiConfig cfg = FuyukiConfig.get();
        if (!cfg.decorCull || cam == null) return false;
        double maxDist = DynamicStabilizer.effectiveDistance(cfg.decorMaxDistance);
        double dx = (pos.getX() + 0.5) - cam.x;
        double dy = (pos.getY() + 0.5) - cam.y;
        double dz = (pos.getZ() + 0.5) - cam.z;
        return dx * dx + dy * dy + dz * dz > maxDist * maxDist;
    }
}
