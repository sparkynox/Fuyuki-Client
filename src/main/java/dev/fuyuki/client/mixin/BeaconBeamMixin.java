package dev.fuyuki.client.mixin;

import dev.fuyuki.client.config.FuyukiConfig;
import net.minecraft.client.renderer.blockentity.BeaconRenderer;
//? if >=1.21.9 {
/*import net.minecraft.client.renderer.blockentity.state.BeaconRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
*///?} else if >=1.21.5 {
/*import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
*///?} else {
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
//?}
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BeaconRenderer.class)
public abstract class BeaconBeamMixin {
    //? if >=1.21.9 {
    /*@Inject(method = "extractRenderState(Lnet/minecraft/world/level/block/entity/BlockEntity;Lnet/minecraft/client/renderer/blockentity/state/BeaconRenderState;FLnet/minecraft/world/phys/Vec3;Lnet/minecraft/client/renderer/feature/ModelFeatureRenderer$CrumblingOverlay;)V",
            at = @At("HEAD"), cancellable = true)
    private void fuyuki$hideBeacon(
            BlockEntity beacon, BeaconRenderState state, float partialTick,
            Vec3 camPos, ModelFeatureRenderer.CrumblingOverlay overlay, CallbackInfo ci
    ) {
        if (FuyukiConfig.get().hideBeaconBeams) ci.cancel();
    }
    *///?} else if >=1.21.5 {
    /*@Inject(method = "render(Lnet/minecraft/world/level/block/entity/BlockEntity;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;IILnet/minecraft/world/phys/Vec3;)V",
            at = @At("HEAD"), cancellable = true)
    private void fuyuki$hideBeacon(
            BlockEntity beacon, float partialTick, PoseStack poseStack,
            MultiBufferSource buf, int light, int overlay, Vec3 camPos, CallbackInfo ci
    ) {
        if (FuyukiConfig.get().hideBeaconBeams) ci.cancel();
    }
    *///?} else {
    @Inject(method = "render(Lnet/minecraft/world/level/block/entity/BeaconBlockEntity;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V",
            at = @At("HEAD"), cancellable = true)
    private void fuyuki$hideBeacon(
            BeaconBlockEntity beacon, float partialTick, PoseStack poseStack,
            MultiBufferSource buf, int light, int overlay, CallbackInfo ci
    ) {
        if (FuyukiConfig.get().hideBeaconBeams) ci.cancel();
    }
    //?}
}
