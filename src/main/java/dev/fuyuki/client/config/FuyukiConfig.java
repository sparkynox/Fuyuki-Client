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
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("fuyuki.json");

    private static FuyukiConfig instance = new FuyukiConfig();

    public Preset preset = Preset.BALANCED;

    // Performance & culling
    public boolean fastMath = true;
    public boolean cullLeaves = true;
    public boolean entityDistanceCull = true;
    public int entityMaxDistance = 48;
    public int itemEntityMaxDistance = 24;
    public int armorStandMaxDistance = 32;
    public boolean blockEntityDistanceCull = true;
    public int blockEntityMaxDistance = 48;
    public boolean entityShadows = false;
    public boolean idleFpsLimit = true;
    public int unfocusedFps = 15;

    // Trash & clutter removal
    public int maxParticles = 600; // 0 = disable all particles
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
            // Some Android filesystems reject ATOMIC_MOVE across mounts.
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
                fastMath = false;
                cullLeaves = false;
                entityDistanceCull = false;
                entityMaxDistance = 128;
                itemEntityMaxDistance = 64;
                armorStandMaxDistance = 64;
                blockEntityDistanceCull = false;
                blockEntityMaxDistance = 128;
                entityShadows = true;
                idleFpsLimit = false;
                unfocusedFps = 60;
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
                fastMath = true;
                cullLeaves = true;
                entityDistanceCull = true;
                entityMaxDistance = 48;
                itemEntityMaxDistance = 24;
                armorStandMaxDistance = 32;
                blockEntityDistanceCull = true;
                blockEntityMaxDistance = 48;
                entityShadows = false;
                idleFpsLimit = true;
                unfocusedFps = 15;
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
                fastMath = true;
                cullLeaves = true;
                entityDistanceCull = true;
                entityMaxDistance = 40;
                itemEntityMaxDistance = 18;
                armorStandMaxDistance = 24;
                blockEntityDistanceCull = true;
                blockEntityMaxDistance = 36;
                entityShadows = false;
                idleFpsLimit = true;
                unfocusedFps = 20;
                maxParticles = 300;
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
                fastMath = true;
                cullLeaves = true;
                entityDistanceCull = true;
                entityMaxDistance = 32;
                itemEntityMaxDistance = 14;
                armorStandMaxDistance = 18;
                blockEntityDistanceCull = true;
                blockEntityMaxDistance = 28;
                entityShadows = false;
                idleFpsLimit = true;
                unfocusedFps = 10;
                maxParticles = 120;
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
        blockEntityMaxDistance = clamp(blockEntityMaxDistance, 12, 160);
        unfocusedFps = clamp(unfocusedFps, 1, 60);
        maxParticles = clamp(maxParticles, 0, 8000);
        hudX = clamp(hudX, 0, 4096);
        hudY = clamp(hudY, 0, 4096);
        if (menuKey <= 0) menuKey = GLFW.GLFW_KEY_RIGHT_SHIFT;
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
