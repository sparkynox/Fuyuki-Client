package dev.fuyuki.client.ui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
//? if >=1.21.6 {
/*import net.minecraft.client.renderer.RenderPipelines;
*///?} else if >=1.21.2 {
/*import net.minecraft.client.renderer.RenderType;
*///?}

public final class UiAssets {
    public static final ResourceLocation MASCOT_BADGE =
            ResourceLocation.fromNamespaceAndPath("fuyuki", "textures/gui/mascot_badge.png");
    public static final ResourceLocation HUD_EMBLEM =
            ResourceLocation.fromNamespaceAndPath("fuyuki", "textures/gui/hud_emblem.png");
    public static final ResourceLocation SAKURA_ICON =
            ResourceLocation.fromNamespaceAndPath("fuyuki", "textures/gui/sakura_icon.png");

    private UiAssets() {}

    public static void drawTexture(GuiGraphics graphics, ResourceLocation texture, int x, int y, int width, int height) {
        //? if >=1.21.6 {
        /*graphics.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, 0.0F, 0.0F, width, height, width, height);
        *///?} else if >=1.21.2 {
        /*graphics.blit(RenderType::guiTextured, texture, x, y, 0.0F, 0.0F, width, height, width, height);
        *///?} else {
        graphics.blit(texture, x, y, 0.0F, 0.0F, width, height, width, height);
        //?}
    }
}
