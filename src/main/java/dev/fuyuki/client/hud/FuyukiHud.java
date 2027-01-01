package dev.fuyuki.client.hud;

import dev.fuyuki.client.config.FuyukiConfig;
import dev.fuyuki.client.core.FrameMetrics;
import dev.fuyuki.client.ui.UiAssets;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import org.lwjgl.glfw.GLFW;

public final class FuyukiHud {
    private static final int BG_COLOR = 0x9C0D0814;
    private static final int GLASS_TOP = 0x30FFFFFF;
    private static final int BORDER_COLOR = 0x55FB7185;
    private static final int DRAG_BORDER = 0xFFFB7185;
    private static final int ACCENT_COLOR = 0xFFFB7185;
    private static final int ROSE_SOFT = 0xFFFDA4AF;
    private static final int TEXT_COLOR = 0xFFFCE7F3;
    private static final int DIM_COLOR = 0xFFC5B6C8;
    private static final int PING_GOOD = 0xFF6EE7B7;
    private static final int PING_WARN = 0xFFFCD34D;
    private static final int PING_BAD = 0xFFFB7185;

    private static long lastMetaBuildNs;
    private static long lastFpsBuildNs;
    private static String lineMain = "Fuyuki";
    private static String linePing = "";
    private static int pingColor = PING_GOOD;
    private static String lineSub = "";
    private static String lineMem = "";
    private static String lineCull = "";
    private static int boxWidth = 108;
    private static int boxHeight = 24;

    private static boolean dragging;
    private static boolean prevMouseDown;
    private static int dragOffsetX;
    private static int dragOffsetY;

    private FuyukiHud() {}

    public static void render(GuiGraphics graphics) {
        FuyukiConfig cfg = FuyukiConfig.get();
        if (!cfg.showHud) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui) return;
        //? if >=1.21.11 {
        /*if (mc.debugEntries.isOverlayVisible()) return;
        *///?} else if >=1.21.9 {
        /*if (mc.debugEntries.isF3Visible()) return;
        *///?} else {
        if (mc.getDebugOverlay().showDebugScreen()) return;
        //?}

        int screenW = mc.getWindow().getGuiScaledWidth();
        int screenH = mc.getWindow().getGuiScaledHeight();
        cfg.hudX = clamp(cfg.hudX, 0, Math.max(0, screenW - boxWidth));
        cfg.hudY = clamp(cfg.hudY, 0, Math.max(0, screenH - boxHeight));
        drawBox(graphics, mc, cfg, false, false);
    }

    public static void renderAndDragOnPause(GuiGraphics graphics, int screenW, int screenH, int mouseX, int mouseY) {
        FuyukiConfig cfg = FuyukiConfig.get();
        if (!cfg.showHud) {
            dragging = false;
            prevMouseDown = false;
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        cfg.hudX = clamp(cfg.hudX, 0, Math.max(0, screenW - boxWidth));
        cfg.hudY = clamp(cfg.hudY, 0, Math.max(0, screenH - boxHeight));

        //? if >=1.21.9 {
        /*long handle = mc.getWindow().handle();
        *///?} else {
        long handle = mc.getWindow().getWindow();
        //?}
        boolean mouseDown = mc.mouseHandler.isLeftPressed()
                || GLFW.glfwGetMouseButton(handle, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;

        int pad = 6;
        boolean hovered = mouseX >= cfg.hudX - pad && mouseX <= cfg.hudX + boxWidth + pad
                && mouseY >= cfg.hudY - pad && mouseY <= cfg.hudY + boxHeight + pad;

        if (mouseDown && !prevMouseDown && hovered) {
            dragging = true;
            dragOffsetX = mouseX - cfg.hudX;
            dragOffsetY = mouseY - cfg.hudY;
        } else if (!mouseDown && dragging) {
            dragging = false;
            FuyukiConfig.save();
        }
        prevMouseDown = mouseDown;

        if (dragging) {
            int nx = snap(mouseX - dragOffsetX, 6, screenW - boxWidth - 6, 8);
            int ny = snap(mouseY - dragOffsetY, 6, screenH - boxHeight - 6, 8);
            cfg.hudX = clamp(nx, 0, Math.max(0, screenW - boxWidth));
            cfg.hudY = clamp(ny, 0, Math.max(0, screenH - boxHeight));
        }

        drawBox(graphics, mc, cfg, true, hovered || dragging);

        String hint = dragging ? "Release to save" : "Hold & drag FPS HUD";
        int hintY = cfg.hudY + boxHeight + 13 > screenH ? Math.max(2, cfg.hudY - 10) : cfg.hudY + boxHeight + 3;
        graphics.drawString(mc.font, hint, cfg.hudX, hintY, hovered || dragging ? ACCENT_COLOR : DIM_COLOR, false);
    }

    public static void snapCorner(int corner) {
        Minecraft mc = Minecraft.getInstance();
        int sw = mc.getWindow().getGuiScaledWidth();
        int sh = mc.getWindow().getGuiScaledHeight();
        FuyukiConfig cfg = FuyukiConfig.get();
        switch (corner) {
            case 0 -> { cfg.hudX = 6; cfg.hudY = 6; }
            case 1 -> { cfg.hudX = Math.max(0, sw - boxWidth - 6); cfg.hudY = 6; }
            case 2 -> { cfg.hudX = 6; cfg.hudY = Math.max(0, sh - boxHeight - 6); }
            case 3 -> { cfg.hudX = Math.max(0, sw - boxWidth - 6); cfg.hudY = Math.max(0, sh - boxHeight - 6); }
            default -> {}
        }
        FuyukiConfig.save();
    }

    public static void resetDragState() {
        if (dragging) {
            FuyukiConfig.save();
        }
        dragging = false;
        prevMouseDown = false;
    }

    private static void drawBox(GuiGraphics graphics, Minecraft mc, FuyukiConfig cfg, boolean pauseMode, boolean highlight) {
        Font font = mc.font;
        long now = System.nanoTime();
        long fpsInterval = cfg.hudRealTimeFps ? 50_000_000L : 250_000_000L;

        if (lastFpsBuildNs == 0L || now - lastFpsBuildNs >= fpsInterval) {
            int displayFps = cfg.hudRealTimeFps && FrameMetrics.realTimeFps > 0
                    ? FrameMetrics.realTimeFps : FrameMetrics.fps;
            StringBuilder main = new StringBuilder().append(displayFps).append(" FPS");
            if (cfg.hudShowFrameTime) {
                main.append("  ").append(String.format("%.1fms", FrameMetrics.avgFrameMs));
            }
            lineMain = main.toString();
            lastFpsBuildNs = now;
        }

        if (lastMetaBuildNs == 0L || now - lastMetaBuildNs >= 250_000_000L) {
            rebuildMeta(cfg);
            lastMetaBuildNs = now;
        }

        int lines = 1;
        if (!lineSub.isEmpty()) lines++;
        if (!lineMem.isEmpty()) lines++;
        if (!lineCull.isEmpty()) lines++;

        int iconPad = cfg.hudShowIcon ? 20 : 0;
        int minH = cfg.hudShowIcon ? 22 : 16;
        boxHeight = Math.max(minH, lines * 10 + 7);
        int textX = cfg.hudX + 6 + iconPad;

        int mainRowW = font.width(lineMain) + (linePing.isEmpty() ? 0 : font.width(linePing) + 8);
        int maxW = mainRowW;
        if (!lineSub.isEmpty()) maxW = Math.max(maxW, font.width(lineSub));
        if (!lineMem.isEmpty()) maxW = Math.max(maxW, font.width(lineMem));
        if (!lineCull.isEmpty()) maxW = Math.max(maxW, font.width(lineCull));
        boxWidth = maxW + 12 + iconPad;

        int x = cfg.hudX;
        int y = cfg.hudY;

        graphics.fill(x, y, x + boxWidth, y + boxHeight, BG_COLOR);
        graphics.fill(x, y, x + boxWidth, y + 1, highlight ? DRAG_BORDER : GLASS_TOP);
        graphics.fill(x, y + boxHeight - 1, x + boxWidth, y + boxHeight, highlight ? DRAG_BORDER : (pauseMode ? 0xAAFB7185 : BORDER_COLOR));
        graphics.fill(x, y, x + 2, y + boxHeight, ACCENT_COLOR);
        graphics.fill(x + boxWidth - 1, y, x + boxWidth, y + boxHeight, highlight ? DRAG_BORDER : BORDER_COLOR);

        if (cfg.hudShowIcon) {
            int iconY = y + (boxHeight - 16) / 2;
            UiAssets.drawTexture(graphics, UiAssets.HUD_EMBLEM, x + 5, iconY, 16, 16);
        }

        int ty = y + 4;
        graphics.drawString(font, lineMain, textX, ty, TEXT_COLOR, false);
        if (!linePing.isEmpty()) {
            graphics.drawString(font, linePing, textX + font.width(lineMain) + 8, ty, pingColor, false);
        }
        ty += 10;
        if (!lineSub.isEmpty()) {
            graphics.drawString(font, lineSub, textX, ty, ROSE_SOFT, false);
            ty += 10;
        }
        if (!lineMem.isEmpty()) {
            graphics.drawString(font, lineMem, textX, ty, DIM_COLOR, false);
            ty += 10;
        }
        if (!lineCull.isEmpty()) {
            graphics.drawString(font, lineCull, textX, ty, DIM_COLOR, false);
        }
    }

    private static void rebuildMeta(FuyukiConfig cfg) {
        if (cfg.hudShowPing) {
            if (FrameMetrics.pingMs >= 0) {
                linePing = FrameMetrics.pingMs + "ms";
                pingColor = FrameMetrics.pingMs < 80 ? PING_GOOD : (FrameMetrics.pingMs < 160 ? PING_WARN : PING_BAD);
            } else {
                linePing = "SP";
                pingColor = DIM_COLOR;
            }
        } else {
            linePing = "";
        }

        lineSub = cfg.hudShowOnePercentLow
                ? "1% Low: " + FrameMetrics.onePercentLowFps + "  [" + cfg.preset.label + "]"
                : "";

        lineMem = cfg.hudShowMemory
                ? "RAM: " + FrameMetrics.memUsedMb + " / " + FrameMetrics.memMaxMb + " MB"
                : "";

        if (cfg.hudShowCullCounts) {
            int occTotal = FrameMetrics.lastEntitiesOccluded + FrameMetrics.lastBeOccluded;
            lineCull = "E:" + FrameMetrics.lastEntitiesDrawn
                    + " C:" + FrameMetrics.lastEntitiesCulled
                    + " BE:" + FrameMetrics.lastBeDrawn
                    + " Occ:" + occTotal;
        } else {
            lineCull = "";
        }
    }

    private static int snap(int value, int minSnap, int maxSnap, int threshold) {
        if (Math.abs(value - minSnap) <= threshold) return minSnap;
        if (Math.abs(value - maxSnap) <= threshold) return maxSnap;
        return value;
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
