package dev.fuyuki.client.mixin;

import dev.fuyuki.client.config.FuyukiConfig;
//? if >=1.21.9 {
/*import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.level.Level;
*///?} else {
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
//? if >=1.21.2 {
/*import net.minecraft.client.renderer.entity.state.EntityRenderState;
*///?} else {
import net.minecraft.world.entity.Entity;
//?}
import net.minecraft.world.level.LevelReader;
//?}
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if >=1.21.9 {
/*@Mixin(EntityRenderer.class)
public abstract class EntityShadowMixin {
    @Inject(method = "extractShadow", at = @At("HEAD"), cancellable = true)
    private void fuyuki$skipShadowExtract(
            EntityRenderState state, Minecraft mc, Level level, CallbackInfo ci
    ) {
        if (!FuyukiConfig.get().entityShadows) {
            ci.cancel();
        }
    }
}
*///?} else {
@Mixin(EntityRenderDispatcher.class)
public abstract class EntityShadowMixin {
    //? if >=1.21.5 {
    /*@Inject(method = "renderShadow", at = @At("HEAD"), cancellable = true)
    private static void fuyuki$skipEntityShadows(
            PoseStack poseStack, MultiBufferSource bufferSource, EntityRenderState state,
            float weight, LevelReader level, float size, CallbackInfo ci
    ) {
        if (!FuyukiConfig.get().entityShadows) {
            ci.cancel();
        }
    }
    *///?} else if >=1.21.2 {
    /*@Inject(method = "renderShadow", at = @At("HEAD"), cancellable = true)
    private static void fuyuki$skipEntityShadows(
            PoseStack poseStack, MultiBufferSource bufferSource, EntityRenderState state,
            float weight, float partialTick, LevelReader level, float size, CallbackInfo ci
    ) {
        if (!FuyukiConfig.get().entityShadows) {
            ci.cancel();
        }
    }
    *///?} else {
    @Inject(method = "renderShadow", at = @At("HEAD"), cancellable = true)
    private static void fuyuki$skipEntityShadows(
            PoseStack poseStack, MultiBufferSource bufferSource, Entity entity,
            float weight, float partialTick, LevelReader level, float size, CallbackInfo ci
    ) {
        if (!FuyukiConfig.get().entityShadows) {
            ci.cancel();
        }
    }
    //?}
}
//?}
