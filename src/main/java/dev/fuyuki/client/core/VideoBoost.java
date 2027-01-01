package dev.fuyuki.client.core;

import dev.fuyuki.client.config.FuyukiConfig;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.PrioritizeChunkUpdates;
//? if <1.21.11 {
import net.minecraft.client.GraphicsStatus;
//?}

/**
 * One-click tune for the heaviest vanilla rendering & RAM knobs plus Fuyuki ultra toggles.
 */
public final class VideoBoost {
    private VideoBoost() {}

    public static void applyMaxBoost() {
        FuyukiConfig cfg = FuyukiConfig.get();
        cfg.lazyLunoEngine = true;
        cfg.dynamicStabilizer = true;
        cfg.chunkPanThrottle = true;
        cfg.disableParticles = true;
        cfg.disableAnimations = true;
        cfg.disableGlint = true;
        cfg.hideBeaconBeams = true;
        cfg.disableWeatherRender = true;
        cfg.disableClouds = true;
        cfg.disableSkyExtras = true;
        cfg.disableMusicTick = true;
        cfg.throttleAnimateTicks = true;
        cfg.cullLeaves = true;
        cfg.entityShadows = false;
        cfg.disableTerrainFog = true;
        cfg.decorCull = true;
        cfg.signTextCull = true;
        cfg.nameTagCull = true;
        cfg.idleFpsLimit = false;
        cfg.unfocusedFps = FuyukiConfig.UNLIMITED_FPS;
        FuyukiConfig.save();

        Minecraft mc = Minecraft.getInstance();
        Options opts = mc.options;
        opts.biomeBlendRadius().set(0);
        opts.mipmapLevels().set(0);
        opts.ambientOcclusion().set(false);
        opts.cloudStatus().set(CloudStatus.OFF);
        opts.entityShadows().set(false);
        opts.entityDistanceScaling().set(0.5);
        opts.prioritizeChunkUpdates().set(PrioritizeChunkUpdates.NONE);
        if (opts.simulationDistance().get() > 5) {
            opts.simulationDistance().set(5);
        }
        opts.framerateLimit().set(FuyukiConfig.UNLIMITED_FPS);

        //? if >=1.21.11 {
        /*opts.cutoutLeaves().set(false);
        opts.improvedTransparency().set(false);
        opts.chunkSectionFadeInTime().set(0.0);
        *///?} else {
        opts.graphicsMode().set(GraphicsStatus.FAST);
        //?}

        opts.save();
        mc.levelRenderer.allChanged();
        trimMemory();
    }

    public static void trimMemory() {
        OcclusionCuller.clearCache();
        LazyLunoEngine.resetCounters();
        System.gc();
    }
}
