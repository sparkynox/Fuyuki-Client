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
 * One-click tune for the heaviest vanilla rendering & RAM knobs (biome blend, mipmaps,
 * chunk upload priority, AO, clouds, and Unlimited FPS).
 */
public final class VideoBoost {
    private VideoBoost() {}

    public static void applyMaxBoost() {
        Minecraft mc = Minecraft.getInstance();
        Options opts = mc.options;

        // Biome blend 5x5 -> 1x1 dramatically speeds up chunk meshing while moving.
        opts.biomeBlendRadius().set(0);
        // Mipmap 0 slashes VRAM, texture atlas RAM, and mobile GPU bandwidth.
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
        System.gc();
    }
}
