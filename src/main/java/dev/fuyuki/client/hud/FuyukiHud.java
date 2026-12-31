package dev.fuyuki.client.hud;

import dev.fuyuki.client.config.FuyukiConfig;
import dev.fuyuki.client.core.FrameMetrics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

public final class FuyukiHud {
    private static final int BG_COLOR = 0xAA0F172A;
    private static final int ACCENT_COLOR = 0xFF7DD3FC;
    private static final int TEXT_COLOR = 0xFFE2E8F0;
    private static final int DIM_COLOR = 0xFF94A3B8;

    private static long lastBuildNs;
    private static String lineMain = "Fuyuki";
    private static String lineSub = "";
    private static String lineMem = "";
    private static String lineCull = "";
    private static int boxWidth = 80;

    private FuyukiHud() {}

    public static void render(GuiGraphics graphics) {
        FuyukiConfig cfg = FuyukiConfig.get();
        if (!cfg.showHud) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui) return;
        // Skip overlap while the F3 debug screen is open.
        //? if >=1.21.11 {
        /*if (mc.debugEntries.isOverlayVisible()) return;
        *///?} else if >=1.21.9 {
        /*if (mc.debugEntries.isF3Visible()) return;
        *///?} else {
        if (mc.getDebugOverlay().showDebugScreen()) return;
        //?}

        Font font = mc.font;
        long now = System.nanoTime();
        if (lastBuildNs == 0L || now - lastBuildNs >= 250_000_000L) {
            rebuildLines(cfg, font);
            lastBuildNs = now;
        }

        int x = cfg.hudX;
        int y = cfg.hudY;
        int lines = 1;
        if (!lineSub.isEmpty()) lines++;
        if (!lineMem.isEmpty()) lines++;
        if (!lineCull.isEmpty()) lines++;

        int height = lines * 10 + 7;
        graphics.fill(x, y, x + boxWidth, y + height, BG_COLOR);
        // Thin icy left bar
        graphics.fill(x, y, x + 2, y + height, ACCENT_COLOR);

        int ty = y + 4;
        graphics.drawString(font, lineMain, x + 6, ty, TEXT_COLOR, false);
        ty += 10;
        if (!lineSub.isEmpty()) {
            graphics.drawString(font, lineSub, x + 6, ty, ACCENT_COLOR, false);
            ty += 10;
        }
        if (!lineMem.isEmpty()) {
            graphics.drawString(font, lineMem, x + 6, ty, DIM_COLOR, false);
            ty += 10;
        }
        if (!lineCull.isEmpty()) {
            graphics.drawString(font, lineCull, x + 6, ty, DIM_COLOR, false);
        }
    }

    private static void rebuildLines(FuyukiConfig cfg, Font font) {
        StringBuilder main = new StringBuilder("Fuyuki  ").append(FrameMetrics.fps).append(" FPS");
        if (cfg.hudShowFrameTime) {
            main.append("  ").append(String.format("%.1fms", FrameMetrics.avgFrameMs));
        }
        lineMain = main.toString();

        lineSub = cfg.hudShowOnePercentLow
                ? "1% Low: " + FrameMetrics.onePercentLowFps + " FPS  [" + cfg.preset.label + "]"
                : "";

        lineMem = cfg.hudShowMemory
                ? "RAM: " + FrameMetrics.memUsedMb + " / " + FrameMetrics.memMaxMb + " MB"
                : "";

        lineCull = cfg.hudShowCullCounts
                ? "E: " + FrameMetrics.lastEntitiesDrawn + " (cull " + FrameMetrics.lastEntitiesCulled + ")"
                  + "  BE: " + FrameMetrics.lastBeDrawn + " (cull " + FrameMetrics.lastBeCulled + ")"
                : "";

        int maxW = font.width(lineMain);
        if (!lineSub.isEmpty()) maxW = Math.max(maxW, font.width(lineSub));
        if (!lineMem.isEmpty()) maxW = Math.max(maxW, font.width(lineMem));
        if (!lineCull.isEmpty()) maxW = Math.max(maxW, font.width(lineCull));
        boxWidth = maxW + 12;
    }
}
