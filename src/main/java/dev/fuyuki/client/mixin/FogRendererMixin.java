package dev.fuyuki.client.mixin;

import dev.fuyuki.client.config.FuyukiConfig;
import net.minecraft.client.Camera;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.material.FogType;
//? if >=1.21.6 {
/*import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogRenderer;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
*///?} else if >=1.21.2 {
/*import net.minecraft.client.renderer.FogParameters;
import net.minecraft.client.renderer.FogRenderer;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
*///?} else {
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.renderer.FogRenderer;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//?}
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;

@Mixin(FogRenderer.class)
public abstract class FogRendererMixin {
    //? if >=1.21.6 {
    /*@Unique
    private boolean fuyuki$clearWorldFog;

    //? if >=1.21.11 {
    /^@Inject(method = "setupFog", at = @At("HEAD"))
    private void fuyuki$checkFogSafety(
            Camera camera, int renderDistance, DeltaTracker deltaTracker, float darkenWorldAmount,
            ClientLevel level, org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<Vector4f> cir
    ) {
        fuyuki$clearWorldFog = fuyuki$canClearFog(camera);
    }
    ^///?} else {
    @Inject(method = "setupFog", at = @At("HEAD"))
    private void fuyuki$checkFogSafety(
            Camera camera, int renderDistance, boolean thickFog, DeltaTracker deltaTracker,
            float darkenWorldAmount, ClientLevel level,
            org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<Vector4f> cir
    ) {
        fuyuki$clearWorldFog = fuyuki$canClearFog(camera);
    }
    //?}

    @ModifyVariable(method = "getBuffer", at = @At("HEAD"), argsOnly = true)
    private FogRenderer.FogMode fuyuki$swapWorldFogBuffer(FogRenderer.FogMode mode) {
        if (fuyuki$clearWorldFog && mode == FogRenderer.FogMode.WORLD) {
            return FogRenderer.FogMode.NONE;
        }
        return mode;
    }
    *///?} else if >=1.21.2 {
    /*@Inject(method = "setupFog", at = @At("HEAD"), cancellable = true)
    private static void fuyuki$clearTerrainFog(
            Camera camera, FogRenderer.FogMode fogMode, Vector4f fogColor,
            float viewDistance, boolean thickFog, float partialTick,
            CallbackInfoReturnable<FogParameters> cir
    ) {
        if (!fuyuki$canClearFog(camera)) return;
        if (fogMode == FogRenderer.FogMode.FOG_TERRAIN || fogMode == FogRenderer.FogMode.FOG_SKY) {
            cir.setReturnValue(FogParameters.NO_FOG);
        }
    }
    *///?} else {
    @Inject(method = "setupFog", at = @At("RETURN"))
    private static void fuyuki$clearTerrainFog(
            Camera camera, FogRenderer.FogMode fogMode, float viewDistance,
            boolean thickFog, float partialTick, CallbackInfo ci
    ) {
        if (!fuyuki$canClearFog(camera)) return;
        if (fogMode == FogRenderer.FogMode.FOG_TERRAIN || fogMode == FogRenderer.FogMode.FOG_SKY) {
            RenderSystem.setShaderFogStart(Float.MAX_VALUE);
            RenderSystem.setShaderFogEnd(Float.MAX_VALUE);
        }
    }
    //?}

    private static boolean fuyuki$canClearFog(Camera camera) {
        if (!FuyukiConfig.get().disableTerrainFog) return false;
        FogType type = camera.getFluidInCamera();
        // Keep lava/powder-snow and blindness/darkness fog intact for fair gameplay.
        if (type == FogType.LAVA || type == FogType.POWDER_SNOW) return false;
        //? if >=1.21.11 {
        /*Entity entity = camera.entity();
        *///?} else {
        Entity entity = camera.getEntity();
        //?}
        if (entity instanceof LivingEntity living
                && (living.hasEffect(MobEffects.BLINDNESS) || living.hasEffect(MobEffects.DARKNESS))) {
            return false;
        }
        return true;
    }
}
