package dev.fuyuki.client.ui;

import com.mojang.blaze3d.platform.NativeImage;
import dev.fuyuki.client.FuyukiClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
//? if >=1.21.6 {
/*import net.minecraft.client.renderer.RenderPipelines;
*///?} else if >=1.21.2 {
/*import net.minecraft.client.renderer.RenderType;
*///?}

import java.io.InputStream;

/**
 * Loads bundled GUI PNGs straight from the mod JAR into DynamicTextures.
 * This works with zero Fabric API dependency (no fabric-resource-loader-v0 required).
 */
public final class UiAssets {
    public static final ResourceLocation MASCOT_BADGE =
            ResourceLocation.fromNamespaceAndPath("fuyuki", "dynamic/mascot_badge");
    public static final ResourceLocation HUD_EMBLEM =
            ResourceLocation.fromNamespaceAndPath("fuyuki", "dynamic/hud_emblem");
    public static final ResourceLocation SAKURA_ICON =
            ResourceLocation.fromNamespaceAndPath("fuyuki", "dynamic/sakura_icon");

    private static boolean initialized;
    private static boolean mascotLoaded;
    private static boolean hudLoaded;
    private static boolean sakuraLoaded;

    private UiAssets() {}

    public static void ensureLoaded() {
        if (initialized) return;
        initialized = true;
        Minecraft mc = Minecraft.getInstance();
        mascotLoaded = registerPng(mc, MASCOT_BADGE, "/assets/fuyuki/textures/gui/mascot_badge.png", "fuyuki_mascot");
        hudLoaded = registerPng(mc, HUD_EMBLEM, "/assets/fuyuki/textures/gui/hud_emblem.png", "fuyuki_hud");
        sakuraLoaded = registerPng(mc, SAKURA_ICON, "/assets/fuyuki/textures/gui/sakura_icon.png", "fuyuki_sakura");
    }

    private static boolean registerPng(Minecraft mc, ResourceLocation id, String resourcePath, String label) {
        try (InputStream in = FuyukiClient.class.getResourceAsStream(resourcePath)) {
            if (in == null) {
                FuyukiClient.LOG.warn("Missing bundled texture: {}", resourcePath);
                return false;
            }
            NativeImage image = NativeImage.read(in);
            //? if >=1.21.5 {
            /*DynamicTexture texture = new DynamicTexture(() -> label, image);
            *///?} else {
            DynamicTexture texture = new DynamicTexture(image);
            //?}
            mc.getTextureManager().register(id, texture);
            return true;
        } catch (Exception e) {
            FuyukiClient.LOG.warn("Failed to register texture {}: {}", resourcePath, e.getMessage());
            return false;
        }
    }

    public static boolean drawTexture(GuiGraphics graphics, ResourceLocation texture, int x, int y, int width, int height) {
        ensureLoaded();
        boolean ready = (texture == MASCOT_BADGE && mascotLoaded)
                || (texture == HUD_EMBLEM && hudLoaded)
                || (texture == SAKURA_ICON && sakuraLoaded);
        if (!ready) return false;

        //? if >=1.21.6 {
        /*graphics.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, 0.0F, 0.0F, width, height, width, height);
        *///?} else if >=1.21.2 {
        /*graphics.blit(RenderType::guiTextured, texture, x, y, 0.0F, 0.0F, width, height, width, height);
        *///?} else {
        graphics.blit(texture, x, y, 0.0F, 0.0F, width, height, width, height);
        //?}
        return true;
    }
}
