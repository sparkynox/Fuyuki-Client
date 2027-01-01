package dev.fuyuki.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.fuyuki.client.FuyukiClient;
import dev.fuyuki.client.core.PlatformInfo;
import net.fabricmc.loader.api.FabricLoader;
import org.lwjgl.glfw.GLFW;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public final class FuyukiConfig {
    public static final int UNLIMITED_FPS = 260;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("fuyuki.json");

    private static FuyukiConfig instance = new FuyukiConfig();

    public Preset preset = Preset.BALANCED;

    // Performance, stability & LazyLuno engine
    public boolean lazyLunoEngine = true;
    public boolean fastMath = true;
    public boolean fastFontCache = true;
    public boolean dynamicStabilizer = true;
    public boolean chunkPanThrottle = true;
    public boolean throttleAnimateTicks = true;
    public boolean disableMusicTick = true;
    public boolean idleFpsLimit = false;
    public int unfocusedFps = UNLIMITED_FPS;

    // Custom rendering & visuals
    public boolean fullBright = false;
    public boolean disableAnimations = false;
    public boolean cullLeaves = true;
    public boolean entityShadows = false;
    public boolean disableGlint = false;
    public boolean fastItems = true;
    public boolean disableViewBob = false;
    public boolean decorCull = true;
    public int decorMaxDistance = 28;

    // Distance & wall occlusion culling
    public boolean occlusionCull = true;
    public boolean cullPlayersBehindWalls = false;
    public boolean entityDistanceCull = true;
    public int entityMaxDistance = 48;
    public int itemEntityMaxDistance = 24;
    public int armorStandMaxDistance = 32;
    public int displayMaxDistance = 32;
    public boolean nameTagCull = true;
    public int nameTagMaxDistance = 24;
    public boolean blockEntityDistanceCull = true;
    public int blockEntityMaxDistance = 48;
    public boolean signTextCull = true;
    public int signTextMaxDistance = 16;
    public boolean hideBeaconBeams = false;

    // Trash, particles & clutter removal
    public boolean disableParticles = false;
    public int maxParticles = 600;
    public boolean dropWeatherParticles = true;
    public boolean dropSmokeParticles = true;
    public boolean dropExplosionParticles = false;
    public boolean dropBreakParticles = false;
    public boolean dropAmbientParticles = true;
    public boolean disableTerrainFog = true;
    public boolean disableWeatherRender = false;
    public boolean disableClouds = false;
    public boolean disableSkyExtras = false;
    public boolean disableTelemetry = true;
    public boolean disableTutorialToasts = true;
    public boolean disableRecipeToasts = true;

    // HUD & controls
    public boolean showHud = true;
    public boolean hudRealTimeFps = true;
    public boolean hudShowIcon = true;
    public boolean hudShowPing = true;
    public boolean hudShowFrameTime = true;
    public boolean hudShowOnePercentLow = true;
    public boolean hudShowMemory = true;
    public boolean hudShowCullCounts = true;
    public int hudX = 6;
    public int hudY = 6;
    public int menuKey = GLFW.GLFW_KEY_RIGHT_SHIFT;

    public static FuyukiConfig get() {
        return instance;
    }

    public static void load() {
        if (Files.exists(CONFIG_PATH)) {
            try (Reader reader = Files.newBufferedReader(CONFIG_PATH)) {
                FuyukiConfig loaded = GSON.fromJson(reader, FuyukiConfig.class);
                if (loaded != null) {
                    loaded.sanitize();
                    instance = loaded;
                    return;
                }
            } catch (Exception e) {
                FuyukiClient.LOG.warn("Failed to read fuyuki.json, recreating defaults", e);
            }
        }

        instance = new FuyukiConfig();
        instance.applyPreset(PlatformInfo.isMobileLauncher() ? Preset.POTATO : Preset.BALANCED);
        save();
    }

    public static void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            Path tmp = CONFIG_PATH.resolveSibling("fuyuki.json.tmp");
            try (Writer writer = Files.newBufferedWriter(tmp)) {
                GSON.toJson(instance, writer);
            }
            Files.move(tmp, CONFIG_PATH, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException e) {
            try (Writer writer = Files.newBufferedWriter(CONFIG_PATH)) {
                GSON.toJson(instance, writer);
            } catch (IOException fallbackErr) {
                FuyukiClient.LOG.warn("Failed to save fuyuki.json", fallbackErr);
            }
        }
    }

    public void applyPreset(Preset target) {
        this.preset = target;
        switch (target) {
            case VANILLA -> {
                lazyLunoEngine = false;
                fastMath = false;
                fastFontCache = false;
                dynamicStabilizer = false;
                chunkPanThrottle = false;
                throttleAnimateTicks = false;
                disableMusicTick = false;
                idleFpsLimit = false;
                unfocusedFps = UNLIMITED_FPS;
                fullBright = false;
                disableAnimations = false;
                cullLeaves = false;
                entityShadows = true;
                disableGlint = false;
                fastItems = false;
                disableViewBob = false;
                decorCull = false;
                decorMaxDistance = 96;
                occlusionCull = false;
                cullPlayersBehindWalls = false;
                entityDistanceCull = false;
                entityMaxDistance = 128;
                itemEntityMaxDistance = 64;
                armorStandMaxDistance = 64;
                displayMaxDistance = 128;
                nameTagCull = false;
                nameTagMaxDistance = 64;
                blockEntityDistanceCull = false;
                blockEntityMaxDistance = 128;
                signTextCull = false;
                signTextMaxDistance = 64;
                hideBeaconBeams = false;
                disableParticles = false;
                maxParticles = 4000;
                dropWeatherParticles = false;
                dropSmokeParticles = false;
                dropExplosionParticles = false;
                dropBreakParticles = false;
                dropAmbientParticles = false;
                disableTerrainFog = false;
                disableWeatherRender = false;
                disableClouds = false;
                disableSkyExtras = false;
                disableTelemetry = true;
                disableTutorialToasts = false;
                disableRecipeToasts = false;
            }
            case BALANCED -> {
                lazyLunoEngine = true;
                fastMath = true;
                fastFontCache = true;
                dynamicStabilizer = true;
                chunkPanThrottle = true;
                throttleAnimateTicks = true;
                disableMusicTick = true;
                idleFpsLimit = false;
                unfocusedFps = UNLIMITED_FPS;
                fullBright = false;
                disableAnimations = false;
                cullLeaves = true;
                entityShadows = false;
                disableGlint = false;
                fastItems = true;
                disableViewBob = false;
                decorCull = true;
                decorMaxDistance = 28;
                occlusionCull = true;
                cullPlayersBehindWalls = false;
                entityDistanceCull = true;
                entityMaxDistance = 48;
                itemEntityMaxDistance = 24;
                armorStandMaxDistance = 32;
                displayMaxDistance = 32;
                nameTagCull = true;
                nameTagMaxDistance = 24;
                blockEntityDistanceCull = true;
                blockEntityMaxDistance = 48;
                signTextCull = true;
                signTextMaxDistance = 16;
                hideBeaconBeams = false;
                disableParticles = false;
                maxParticles = 600;
                dropWeatherParticles = true;
                dropSmokeParticles = true;
                dropExplosionParticles = false;
                dropBreakParticles = false;
                dropAmbientParticles = true;
                disableTerrainFog = true;
                disableWeatherRender = false;
                disableClouds = false;
                disableSkyExtras = false;
                disableTelemetry = true;
                disableTutorialToasts = true;
                disableRecipeToasts = true;
            }
            case COMPETITIVE -> {
                lazyLunoEngine = true;
                fastMath = true;
                fastFontCache = true;
                dynamicStabilizer = true;
                chunkPanThrottle = true;
                throttleAnimateTicks = true;
                disableMusicTick = true;
                idleFpsLimit = false;
                unfocusedFps = UNLIMITED_FPS;
                fullBright = true;
                disableAnimations = true;
                cullLeaves = true;
                entityShadows = false;
                disableGlint = true;
                fastItems = true;
                disableViewBob = true;
                decorCull = true;
                decorMaxDistance = 22;
                occlusionCull = true;
                cullPlayersBehindWalls = false;
                entityDistanceCull = true;
                entityMaxDistance = 40;
                itemEntityMaxDistance = 18;
                armorStandMaxDistance = 24;
                displayMaxDistance = 24;
                nameTagCull = true;
                nameTagMaxDistance = 20;
                blockEntityDistanceCull = true;
                blockEntityMaxDistance = 36;
                signTextCull = true;
                signTextMaxDistance = 12;
                hideBeaconBeams = true;
                disableParticles = false;
                maxParticles = 240;
                dropWeatherParticles = true;
                dropSmokeParticles = true;
                dropExplosionParticles = true;
                dropBreakParticles = true;
                dropAmbientParticles = true;
                disableTerrainFog = true;
                disableWeatherRender = true;
                disableClouds = true;
                disableSkyExtras = true;
                disableTelemetry = true;
                disableTutorialToasts = true;
                disableRecipeToasts = true;
            }
            case POTATO -> {
                lazyLunoEngine = true;
                fastMath = true;
                fastFontCache = true;
                dynamicStabilizer = true;
                chunkPanThrottle = true;
                throttleAnimateTicks = true;
                disableMusicTick = true;
                idleFpsLimit = false;
                unfocusedFps = UNLIMITED_FPS;
                fullBright = false;
                disableAnimations = true;
                cullLeaves = true;
                entityShadows = false;
                disableGlint = true;
                fastItems = true;
                disableViewBob = true;
                decorCull = true;
                decorMaxDistance = 16;
                occlusionCull = true;
                cullPlayersBehindWalls = false;
                entityDistanceCull = true;
                entityMaxDistance = 28;
                itemEntityMaxDistance = 12;
                armorStandMaxDistance = 16;
                displayMaxDistance = 16;
                nameTagCull = true;
                nameTagMaxDistance = 14;
                blockEntityDistanceCull = true;
                blockEntityMaxDistance = 22;
                signTextCull = true;
                signTextMaxDistance = 8;
                hideBeaconBeams = true;
                disableParticles = true;
                maxParticles = 0;
                dropWeatherParticles = true;
                dropSmokeParticles = true;
                dropExplosionParticles = true;
                dropBreakParticles = true;
                dropAmbientParticles = true;
                disableTerrainFog = true;
                disableWeatherRender = true;
                disableClouds = true;
                disableSkyExtras = true;
                disableTelemetry = true;
                disableTutorialToasts = true;
                disableRecipeToasts = true;
            }
            case CUSTOM -> {}
        }
        sanitize();
    }

    public void markCustom() {
        this.preset = Preset.CUSTOM;
    }

    public void sanitize() {
        if (preset == null) preset = Preset.BALANCED;
        entityMaxDistance = clamp(entityMaxDistance, 12, 160);
        itemEntityMaxDistance = clamp(itemEntityMaxDistance, 6, 96);
        armorStandMaxDistance = clamp(armorStandMaxDistance, 8, 96);
        displayMaxDistance = clamp(displayMaxDistance, 8, 128);
        nameTagMaxDistance = clamp(nameTagMaxDistance, 6, 64);
        blockEntityMaxDistance = clamp(blockEntityMaxDistance, 12, 160);
        decorMaxDistance = clamp(decorMaxDistance, 8, 96);
        signTextMaxDistance = clamp(signTextMaxDistance, 4, 64);
        unfocusedFps = clamp(unfocusedFps, 10, UNLIMITED_FPS);
        maxParticles = clamp(maxParticles, 0, 8000);
        hudX = clamp(hudX, 0, 4096);
        hudY = clamp(hudY, 0, 4096);
        if (menuKey <= 0) menuKey = GLFW.GLFW_KEY_RIGHT_SHIFT;
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
