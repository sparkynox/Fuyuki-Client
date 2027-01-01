package dev.fuyuki.client.core;

import dev.fuyuki.client.FuyukiClient;
import dev.fuyuki.client.config.FuyukiConfig;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.PrioritizeChunkUpdates;
//? if <1.21.11 {
import net.minecraft.client.GraphicsStatus;
//?}

/**
 * Auto-default Max Boost Video with reversible VideoBackup snapshot so players
 * get instant boosted settings on first launch and can undo anytime.
 */
public final class VideoBoost {
    private static boolean bootChecked;

    private VideoBoost() {}

    public static void onClientReady() {
        if (bootChecked) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.options == null || mc.levelRenderer == null) return;
        bootChecked = true;

        FuyukiConfig cfg = FuyukiConfig.get();
        if (cfg.autoMaxBoost && !cfg.autoMaxBoostApplied) {
            applyMaxBoost(false);
            cfg.autoMaxBoostApplied = true;
            FuyukiConfig.save();
            FuyukiClient.LOG.info("Applied default Fuyuki Max Boost Video (original settings backed up).");
        }
    }

    public static void applyMaxBoost() {
        applyMaxBoost(true);
    }

    private static void applyMaxBoost(boolean rebuildChunks) {
        Minecraft mc = Minecraft.getInstance();
        Options opts = mc.options;
        FuyukiConfig cfg = FuyukiConfig.get();

        // Save user's original vanilla settings once before modifying them.
        if (!cfg.videoBackup.saved) {
            saveBackup(opts, cfg.videoBackup);
        }

        cfg.lazyLunoEngine = true;
        cfg.throttleAnimateTicks = true;
        cfg.throttleLightmap = true;
        cfg.disableAnimations = true;
        cfg.disableGlint = true;
        cfg.hideBeaconBeams = true;
        cfg.disableWeatherRender = true;
        cfg.disableClouds = true;
        cfg.cullLeaves = true;
        cfg.entityShadows = false;
        cfg.disableTerrainFog = true;
        cfg.decorCull = true;
        cfg.signTextCull = true;
        cfg.nameTagCull = true;
        cfg.idleFpsLimit = false;
        cfg.unfocusedFps = FuyukiConfig.UNLIMITED_FPS;
        if (PlatformInfo.isMobileLauncher()) {
            cfg.disableParticles = true;
        }
        cfg.autoMaxBoostApplied = true;
        FuyukiConfig.save();

        // Render distance is the single biggest FPS lever.
        int maxRd = PlatformInfo.isMobileLauncher() ? 6 : 8;
        if (opts.renderDistance().get() > maxRd) {
            opts.renderDistance().set(maxRd);
        }
        if (opts.simulationDistance().get() > 5) {
            opts.simulationDistance().set(5);
        }
        opts.biomeBlendRadius().set(0);
        opts.mipmapLevels().set(0);
        opts.ambientOcclusion().set(false);
        opts.cloudStatus().set(CloudStatus.OFF);
        opts.entityShadows().set(false);
        opts.entityDistanceScaling().set(0.5);
        opts.prioritizeChunkUpdates().set(PrioritizeChunkUpdates.NONE);
        opts.framerateLimit().set(FuyukiConfig.UNLIMITED_FPS);

        //? if >=1.21.11 {
        /*opts.cutoutLeaves().set(false);
        opts.improvedTransparency().set(false);
        opts.chunkSectionFadeInTime().set(0.0);
        *///?} else {
        opts.graphicsMode().set(GraphicsStatus.FAST);
        //?}

        opts.save();
        if (rebuildChunks && mc.level != null) {
            mc.levelRenderer.allChanged();
        }
        trimMemory();
    }

    public static boolean restoreBackup() {
        FuyukiConfig cfg = FuyukiConfig.get();
        FuyukiConfig.VideoBackup b = cfg.videoBackup;
        if (!b.saved) return false;

        Minecraft mc = Minecraft.getInstance();
        Options opts = mc.options;
        opts.renderDistance().set(clamp(b.renderDistance, 2, 32));
        opts.simulationDistance().set(clamp(b.simDistance, 5, 32));
        opts.biomeBlendRadius().set(clamp(b.biomeBlend, 0, 7));
        opts.mipmapLevels().set(clamp(b.mipmapLevels, 0, 4));
        opts.ambientOcclusion().set(b.ambientOcclusion);
        opts.entityShadows().set(b.entityShadows);
        opts.entityDistanceScaling().set(Math.max(0.5, Math.min(5.0, b.entityDistanceScaling)));
        opts.framerateLimit().set(clamp(b.framerateLimit, 10, FuyukiConfig.UNLIMITED_FPS));
        try {
            opts.cloudStatus().set(CloudStatus.valueOf(b.cloudStatus));
        } catch (IllegalArgumentException ignored) {}
        try {
            opts.prioritizeChunkUpdates().set(PrioritizeChunkUpdates.valueOf(b.chunkPriority));
        } catch (IllegalArgumentException ignored) {}

        //? if >=1.21.11 {
        /*opts.cutoutLeaves().set(b.cutoutLeaves);
        opts.improvedTransparency().set(b.improvedTransparency);
        opts.chunkSectionFadeInTime().set(b.chunkFadeInTime);
        *///?} else {
        try {
            opts.graphicsMode().set(GraphicsStatus.valueOf(b.graphicsMode));
        } catch (IllegalArgumentException ignored) {}
        //?}

        opts.save();
        cfg.autoMaxBoostApplied = false;
        FuyukiConfig.save();
        if (mc.level != null) {
            mc.levelRenderer.allChanged();
        }
        return true;
    }

    public static void rebuildChunksIfInWorld() {
        Minecraft mc = Minecraft.getInstance();
        if (mc != null && mc.level != null && mc.levelRenderer != null) {
            mc.levelRenderer.allChanged();
        }
    }

    public static void trimMemory() {
        OcclusionCuller.clearCache();
        LazyLunoEngine.resetCounters();
        System.gc();
    }

    private static void saveBackup(Options opts, FuyukiConfig.VideoBackup b) {
        b.renderDistance = opts.renderDistance().get();
        b.simDistance = opts.simulationDistance().get();
        b.biomeBlend = opts.biomeBlendRadius().get();
        b.mipmapLevels = opts.mipmapLevels().get();
        b.ambientOcclusion = opts.ambientOcclusion().get();
        b.cloudStatus = opts.cloudStatus().get().name();
        b.entityShadows = opts.entityShadows().get();
        b.entityDistanceScaling = opts.entityDistanceScaling().get();
        b.chunkPriority = opts.prioritizeChunkUpdates().get().name();
        b.framerateLimit = opts.framerateLimit().get();
        //? if >=1.21.11 {
        /*b.cutoutLeaves = opts.cutoutLeaves().get();
        b.improvedTransparency = opts.improvedTransparency().get();
        b.chunkFadeInTime = opts.chunkSectionFadeInTime().get();
        *///?} else {
        b.graphicsMode = opts.graphicsMode().get().name();
        //?}
        b.saved = true;
    }

    private static int clamp(int v, int min, int max) {
        return Math.max(min, Math.min(max, v));
    }
}
