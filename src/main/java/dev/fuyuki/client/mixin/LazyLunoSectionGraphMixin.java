package dev.fuyuki.client.mixin;

import dev.fuyuki.client.core.LazyLunoEngine;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.SectionOcclusionGraph;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
//? if >=1.21.2 {
/*import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
*///?}
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(SectionOcclusionGraph.class)
public abstract class LazyLunoSectionGraphMixin {
    //? if >=1.21.2 {
    /*@Inject(method = "update", at = @At("HEAD"), cancellable = true)
    private void fuyuki$lazyGraphUpdate(
            boolean smartCull, Camera camera, Frustum frustum,
            List<SectionRenderDispatcher.RenderSection> visibleSections, LongOpenHashSet loadedEmptySections,
            CallbackInfo ci
    ) {
        LazyLunoEngine.updateCamera(camera);
        if (LazyLunoEngine.shouldSkipGraphUpdate(smartCull)) {
            ci.cancel();
        }
    }
    *///?} else {
    @Inject(method = "update", at = @At("HEAD"), cancellable = true)
    private void fuyuki$lazyGraphUpdate(
            boolean smartCull, Camera camera, Frustum frustum,
            List<SectionRenderDispatcher.RenderSection> visibleSections,
            CallbackInfo ci
    ) {
        LazyLunoEngine.updateCamera(camera);
        if (LazyLunoEngine.shouldSkipGraphUpdate(smartCull)) {
            ci.cancel();
        }
    }
    //?}
}
