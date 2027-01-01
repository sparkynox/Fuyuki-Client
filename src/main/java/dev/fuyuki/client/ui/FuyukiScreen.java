package dev.fuyuki.client.ui;

import dev.fuyuki.client.FuyukiClient;
import dev.fuyuki.client.config.FuyukiConfig;
import dev.fuyuki.client.config.Preset;
import dev.fuyuki.client.core.Compat;
import dev.fuyuki.client.core.FrameMetrics;
import dev.fuyuki.client.core.PlatformInfo;
import dev.fuyuki.client.core.VideoBoost;
import dev.fuyuki.client.hud.FuyukiHud;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

/**
 * Custom translucent frosted-glass UI with Sakura-Crimson styling.
 * Draws zero vanilla Minecraft button textures and runs without blur shaders.
 */
public final class FuyukiScreen extends Screen {
    private enum Tab {
        PERF("Perf"),
        RENDER("Render"),
        CULL("Cull"),
        TRASH("Trash"),
        HUD("HUD");

        final String label;
        Tab(String label) { this.label = label; }
    }

    private static final int[] FPS_STEPS = {30, 60, 90, 120, 144, 165, 240, FuyukiConfig.UNLIMITED_FPS};
    private static final int[] IDLE_STEPS = {10, 15, 20, 30, 60, 120, FuyukiConfig.UNLIMITED_FPS};

    // Frosted glass palette
    private static final int BACKDROP_TOP = 0x5807050C;
    private static final int BACKDROP_BOT = 0x7A120A18;
    private static final int GLASS_BG = 0xA8110C18;
    private static final int GLASS_HEADER = 0x521C1324;
    private static final int GLASS_CARD = 0x521C1426;
    private static final int GLASS_CARD_HOVER = 0x5C2B1B30;
    private static final int GLASS_SPECULAR = 0x3AFFFFFF;
    private static final int GLASS_RIM = 0x66FB7185;
    private static final int ACCENT = 0xFFFB7185;
    private static final int ACCENT_GLOW = 0x38FB7185;
    private static final int CRIMSON = 0xFFE11D48;
    private static final int SWITCH_OFF = 0x33FFFFFF;
    private static final int TEXT_MAIN = 0xFFFCE7F3;
    private static final int TEXT_MUTED = 0xFFC5B6C8;
    private static final int PING_GOOD = 0xFF6EE7B7;

    private final Screen parent;
    private Tab tab = Tab.PERF;
    private String flashMsg = "";
    private long flashUntilNs;

    private final List<Control> controls = new ArrayList<>();
    private boolean prevDown;
    private Slider activeSlider;

    public FuyukiScreen(Screen parent) {
        super(Component.literal("Fuyuki Client"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        rebuildLayout();
    }

    private void rebuildLayout() {
        controls.clear();
        activeSlider = null;
        FuyukiConfig cfg = FuyukiConfig.get();

        int panelW = Math.min(392, this.width - 24);
        int panelH = Math.min(256, this.height - 20);
        int px = (this.width - panelW) / 2;
        int py = (this.height - panelH) / 2;

        // Tab pills inside header bottom
        Tab[] tabs = Tab.values();
        int tabGap = 4;
        int innerW = panelW - 24;
        int tabW = (innerW - tabGap * (tabs.length - 1)) / tabs.length;
        int tabY = py + 48;
        for (int i = 0; i < tabs.length; i++) {
            Tab t = tabs[i];
            int tx = px + 12 + i * (tabW + tabGap);
            controls.add(new TabPill(tx, tabY, tabW, 18, t));
        }

        // 2-column content grid
        int colGap = 8;
        int colW = (innerW - colGap) / 2;
        int left = px + 12;
        int right = left + colW + colGap;
        int y = py + 76;
        int rowH = 22;
        int step = 26;

        switch (tab) {
            case PERF -> {
                addToggle(left, y, colW, rowH, "LazyLuno Engine", () -> cfg.lazyLunoEngine, v -> cfg.lazyLunoEngine = v);
                addToggle(right, y, colW, rowH, "Dynamic Stabilizer", () -> cfg.dynamicStabilizer, v -> cfg.dynamicStabilizer = v);
                y += step;

                addToggle(left, y, colW, rowH, "Lightmap Throttle", () -> cfg.throttleLightmap, v -> cfg.throttleLightmap = v);
                addToggle(right, y, colW, rowH, "Throttle AnimTick", () -> cfg.throttleAnimateTicks, v -> cfg.throttleAnimateTicks = v);
                y += step;

                addSlider(left, y, colW, rowH, "Render Dist", 2, 16,
                        () -> this.minecraft != null ? this.minecraft.options.renderDistance().get() : 6,
                        v -> {
                            if (this.minecraft != null) {
                                this.minecraft.options.renderDistance().set(v);
                                this.minecraft.options.save();
                            }
                        });
                addToggle(right, y, colW, rowH, "Auto Max Boost", () -> cfg.autoMaxBoost, v -> cfg.autoMaxBoost = v);
                y += step;

                addAction(left, y, colW, rowH, maxFpsText(), false, () -> {
                    int next = nextStep(FPS_STEPS, getGameFpsCap());
                    if (this.minecraft != null) {
                        this.minecraft.options.framerateLimit().set(next);
                        this.minecraft.options.save();
                    }
                    rebuildLayout();
                });

                addAction(right, y, colW, rowH, idleFpsText(cfg), false, () -> {
                    cfg.unfocusedFps = nextStep(IDLE_STEPS, cfg.unfocusedFps);
                    cfg.idleFpsLimit = cfg.unfocusedFps < FuyukiConfig.UNLIMITED_FPS;
                    cfg.markCustom();
                    FuyukiConfig.save();
                    rebuildLayout();
                });
                y += step;

                addAction(left, y, colW, rowH, "Preset: " + cfg.preset.label, true, () -> {
                    Preset next = cfg.preset.nextStandard();
                    cfg.applyPreset(next);
                    if (next == Preset.VANILLA) {
                        VideoBoost.restoreBackup();
                    }
                    FuyukiConfig.save();
                    VideoBoost.rebuildChunksIfInWorld();
                    flash("Preset: " + cfg.preset.label);
                    rebuildLayout();
                });

                addAction(right, y, colW, rowH, "Max Boost Video", true, () -> {
                    VideoBoost.applyMaxBoost();
                    flash("Boost applied (backup saved)");
                    rebuildLayout();
                });
            }
            case RENDER -> {
                addToggle(left, y, colW, rowH, "Full Bright (Gamma)", () -> cfg.fullBright, v -> cfg.fullBright = v);
                addToggle(right, y, colW, rowH, "Disable Animations", () -> cfg.disableAnimations, v -> cfg.disableAnimations = v);
                y += step;

                addToggle(left, y, colW, rowH, "Cull Inner Leaves", () -> cfg.cullLeaves, v -> {
                    cfg.cullLeaves = v;
                    VideoBoost.rebuildChunksIfInWorld();
                });
                addToggle(right, y, colW, rowH, "Entity Shadows", () -> cfg.entityShadows, v -> cfg.entityShadows = v);
                y += step;

                addToggle(left, y, colW, rowH, "Disable Glint", () -> cfg.disableGlint, v -> cfg.disableGlint = v);
                addToggle(right, y, colW, rowH, "Hide Beacon Beam", () -> cfg.hideBeaconBeams, v -> cfg.hideBeaconBeams = v);
                y += step;

                addToggle(left, y, colW, rowH, "No View Bob", () -> cfg.disableViewBob, v -> cfg.disableViewBob = v);
                addToggle(right, y, colW, rowH, "Decor / Book Cull", () -> cfg.decorCull, v -> cfg.decorCull = v);
                y += step;

                addSlider(left, y, colW, rowH, "Decor Dist", 8, 96, () -> cfg.decorMaxDistance, v -> cfg.decorMaxDistance = v);
                addToggle(right, y, colW, rowH, "Terrain Fog Off", () -> cfg.disableTerrainFog, v -> cfg.disableTerrainFog = v);
            }
            case CULL -> {
                addToggle(left, y, colW, rowH, "Wall Occlusion", () -> cfg.occlusionCull, v -> cfg.occlusionCull = v);
                addToggle(right, y, colW, rowH, "Occlude Players", () -> cfg.cullPlayersBehindWalls, v -> cfg.cullPlayersBehindWalls = v);
                y += step;

                addToggle(left, y, colW, rowH, "Entity Cull", () -> cfg.entityDistanceCull, v -> cfg.entityDistanceCull = v);
                addSlider(right, y, colW, rowH, "Entity Dist", 12, 160, () -> cfg.entityMaxDistance, v -> cfg.entityMaxDistance = v);
                y += step;

                addSlider(left, y, colW, rowH, "Display Dist", 8, 128, () -> cfg.displayMaxDistance, v -> cfg.displayMaxDistance = v);
                addToggle(right, y, colW, rowH, "NameTag Cull", () -> cfg.nameTagCull, v -> cfg.nameTagCull = v);
                y += step;

                addToggle(left, y, colW, rowH, "BlockEntity Cull", () -> cfg.blockEntityDistanceCull, v -> cfg.blockEntityDistanceCull = v);
                addSlider(right, y, colW, rowH, "BE Dist", 12, 160, () -> cfg.blockEntityMaxDistance, v -> cfg.blockEntityMaxDistance = v);
                y += step;

                addToggle(left, y, colW, rowH, "Sign Text Cull", () -> cfg.signTextCull, v -> cfg.signTextCull = v);
                addSlider(right, y, colW, rowH, "Sign Dist", 4, 64, () -> cfg.signTextMaxDistance, v -> cfg.signTextMaxDistance = v);
            }
            case TRASH -> {
                addToggle(left, y, colW, rowH, "Disable Particles", () -> cfg.disableParticles, v -> cfg.disableParticles = v);
                addSlider(right, y, colW, rowH, "Max Particles", 0, 2000, () -> cfg.maxParticles, v -> cfg.maxParticles = v);
                y += step;

                addToggle(left, y, colW, rowH, "Drop Weather Fx", () -> cfg.dropWeatherParticles, v -> cfg.dropWeatherParticles = v);
                addToggle(right, y, colW, rowH, "Drop Smoke Fx", () -> cfg.dropSmokeParticles, v -> cfg.dropSmokeParticles = v);
                y += step;

                addToggle(left, y, colW, rowH, "Drop Ambient Fx", () -> cfg.dropAmbientParticles, v -> cfg.dropAmbientParticles = v);
                addToggle(right, y, colW, rowH, "Drop Break Fx", () -> cfg.dropBreakParticles, v -> cfg.dropBreakParticles = v);
                y += step;

                addToggle(left, y, colW, rowH, "Hide Rain/Snow", () -> cfg.disableWeatherRender, v -> cfg.disableWeatherRender = v);
                addToggle(right, y, colW, rowH, "Hide Clouds", () -> cfg.disableClouds, v -> cfg.disableClouds = v);
                y += step;

                addToggle(left, y, colW, rowH, "Hide Sky / Stars", () -> cfg.disableSkyExtras, v -> cfg.disableSkyExtras = v);
                addToggle(right, y, colW, rowH, "Mute Music Tick", () -> cfg.disableMusicTick, v -> cfg.disableMusicTick = v);
            }
            case HUD -> {
                addToggle(left, y, colW, rowH, "Show HUD", () -> cfg.showHud, v -> cfg.showHud = v);
                addToggle(right, y, colW, rowH, "Real-Time FPS", () -> cfg.hudRealTimeFps, v -> cfg.hudRealTimeFps = v);
                y += step;

                addToggle(left, y, colW, rowH, "HUD Ping / MS", () -> cfg.hudShowPing, v -> cfg.hudShowPing = v);
                addToggle(right, y, colW, rowH, "HUD Cat Icon", () -> cfg.hudShowIcon, v -> cfg.hudShowIcon = v);
                y += step;

                addToggle(left, y, colW, rowH, "Frame Time (ms)", () -> cfg.hudShowFrameTime, v -> cfg.hudShowFrameTime = v);
                addToggle(right, y, colW, rowH, "1% Low FPS", () -> cfg.hudShowOnePercentLow, v -> cfg.hudShowOnePercentLow = v);
                y += step;

                addToggle(left, y, colW, rowH, "RAM Usage", () -> cfg.hudShowMemory, v -> cfg.hudShowMemory = v);
                addToggle(right, y, colW, rowH, "Cull / Occ Stats", () -> cfg.hudShowCullCounts, v -> cfg.hudShowCullCounts = v);
                y += step;

                int cW = (innerW - 12) / 4;
                addAction(left, y, cW, rowH, "Top-L", false, () -> { FuyukiHud.snapCorner(0); flash("HUD -> Top-Left"); });
                addAction(left + cW + 4, y, cW, rowH, "Top-R", false, () -> { FuyukiHud.snapCorner(1); flash("HUD -> Top-Right"); });
                addAction(left + (cW + 4) * 2, y, cW, rowH, "Bot-L", false, () -> { FuyukiHud.snapCorner(2); flash("HUD -> Bottom-Left"); });
                addAction(left + (cW + 4) * 3, y, cW, rowH, "Bot-R", false, () -> { FuyukiHud.snapCorner(3); flash("HUD -> Bottom-Right"); });
            }
        }

        // Bottom footer glass pills
        int footY = py + panelH - 28;
        int fW = 86;
        addAction(px + 12, footY, fW, 20, "Trim RAM", false, () -> {
            VideoBoost.trimMemory();
            flash("Cleared caches & trimmed memory");
        });
        addAction(px + 12 + fW + 6, footY, fW + 8, 20, "Restore Video", false, () -> {
            boolean restored = VideoBoost.restoreBackup();
            flash(restored ? "Restored original video settings" : "No backup saved yet");
            rebuildLayout();
        });
        addAction(px + panelW - 12 - 84, footY, 84, 20, "Done", true, this::onClose);
    }

    private void addToggle(int x, int y, int w, int h, String label, BooleanSupplier getter, Consumer<Boolean> setter) {
        controls.add(new Toggle(x, y, w, h, label, getter, setter));
    }

    private void addSlider(int x, int y, int w, int h, String label, int min, int max, IntSupplier getter, IntConsumer setter) {
        controls.add(new Slider(x, y, w, h, label, min, max, getter, setter));
    }

    private void addAction(int x, int y, int w, int h, String label, boolean accent, Runnable action) {
        controls.add(new ActionPill(x, y, w, h, label, accent, action));
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        // Drawn once in render() so super.render() doesn't double-darken the glass transparency.
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fillGradient(0, 0, this.width, this.height, BACKDROP_TOP, BACKDROP_BOT);
        handlePointer(mouseX, mouseY);

        int panelW = Math.min(392, this.width - 24);
        int panelH = Math.min(256, this.height - 20);
        int px = (this.width - panelW) / 2;
        int py = (this.height - panelH) / 2;

        // Outer translucent glass panel + subtle sheen
        drawGlassRect(graphics, px, py, panelW, panelH, GLASS_BG, GLASS_SPECULAR, GLASS_RIM);
        graphics.fill(px + 1, py + 1, px + panelW - 1, py + 43, GLASS_HEADER);
        graphics.fill(px + 12, py + 43, px + panelW - 12, py + 44, 0x26FFFFFF);

        // Mascot PNG badge & title
        UiAssets.drawTexture(graphics, UiAssets.MASCOT_BADGE, px + 12, py + 6, 32, 32);
        UiAssets.drawTexture(graphics, UiAssets.SAKURA_ICON, px + panelW - 26, py + 11, 14, 14);

        graphics.drawString(this.font, "Fuyuki Client  v" + FuyukiClient.VERSION, px + 50, py + 10, TEXT_MAIN, false);

        String env = PlatformInfo.isMobileLauncher() ? "Pojav" : "PC";
        int curFps = FrameMetrics.realTimeFps > 0 ? FrameMetrics.realTimeFps : FrameMetrics.fps;
        String ping = FrameMetrics.pingMs >= 0 ? FrameMetrics.pingMs + "ms" : "SP";
        String meta = env + " • " + curFps + " FPS • " + ping + " • " + FrameMetrics.memUsedMb + "MB • LL:" + dev.fuyuki.client.core.LazyLunoEngine.savedStalls;
        graphics.drawString(this.font, meta, px + 50, py + 23, TEXT_MUTED, false);

        if (Compat.hasAnyOverlap()) {
            String note = "Compat: " + Compat.summary();
            int nw = this.font.width(note);
            graphics.drawString(this.font, note, px + panelW - 32 - nw, py + 13, PING_GOOD, false);
        }

        // Controls
        for (Control c : controls) {
            c.render(graphics, this.font, mouseX, mouseY);
        }

        // Status flash inside footer center
        int footY = py + panelH - 22;
        if (!flashMsg.isEmpty() && System.nanoTime() < flashUntilNs) {
            graphics.drawCenteredString(this.font, flashMsg, px + panelW / 2 + 12, footY, ACCENT);
        }

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    private void handlePointer(int mouseX, int mouseY) {
        if (this.minecraft == null) return;
        //? if >=1.21.9 {
        /*long handle = this.minecraft.getWindow().handle();
        *///?} else {
        long handle = this.minecraft.getWindow().getWindow();
        //?}
        boolean down = this.minecraft.mouseHandler.isLeftPressed()
                || GLFW.glfwGetMouseButton(handle, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;

        if (down && !prevDown) {
            for (Control c : controls) {
                if (c.contains(mouseX, mouseY)) {
                    if (c instanceof Slider s) {
                        activeSlider = s;
                        s.applyFromMouse(mouseX);
                    } else {
                        c.onClick();
                    }
                    break;
                }
            }
        } else if (down && activeSlider != null) {
            activeSlider.applyFromMouse(mouseX);
        } else if (!down && prevDown && activeSlider != null) {
            activeSlider = null;
            FuyukiConfig.save();
        }
        prevDown = down;
    }

    private static void drawGlassRect(GuiGraphics g, int x, int y, int w, int h, int fill, int topBorder, int botBorder) {
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, fill);
        g.fill(x + 1, y, x + w - 1, y + 1, topBorder);
        g.fill(x + 1, y + h - 1, x + w - 1, y + h, botBorder);
        g.fill(x, y + 1, x + 1, y + h - 1, topBorder);
        g.fill(x + w - 1, y + 1, x + w, y + h - 1, botBorder);
    }

    private int getGameFpsCap() {
        return this.minecraft != null ? this.minecraft.options.framerateLimit().get() : FuyukiConfig.UNLIMITED_FPS;
    }

    private String maxFpsText() {
        int val = getGameFpsCap();
        return "Max FPS: " + (val >= FuyukiConfig.UNLIMITED_FPS ? "Unlimited" : val);
    }

    private static String idleFpsText(FuyukiConfig cfg) {
        if (!cfg.idleFpsLimit || cfg.unfocusedFps >= FuyukiConfig.UNLIMITED_FPS) {
            return "Idle: Unlimited";
        }
        return "Idle: " + cfg.unfocusedFps + " FPS";
    }

    private static int nextStep(int[] steps, int current) {
        for (int s : steps) {
            if (s > current) return s;
        }
        return steps[0];
    }

    private void flash(String msg) {
        flashMsg = msg;
        flashUntilNs = System.nanoTime() + 2_500_000_000L;
    }

    @Override
    public void onClose() {
        FuyukiConfig.save();
        if (this.minecraft != null) {
            this.minecraft.setScreen(parent);
        }
    }

    private abstract static class Control {
        final int x, y, w, h;
        Control(int x, int y, int w, int h) { this.x = x; this.y = y; this.w = w; this.h = h; }
        boolean contains(int mx, int my) { return mx >= x && mx <= x + w && my >= y && my <= y + h; }
        void onClick() {}
        abstract void render(GuiGraphics g, net.minecraft.client.gui.Font font, int mx, int my);
    }

    private final class TabPill extends Control {
        final Tab target;
        TabPill(int x, int y, int w, int h, Tab target) { super(x, y, w, h); this.target = target; }

        @Override
        void onClick() {
            if (tab != target) {
                tab = target;
                rebuildLayout();
            }
        }

        @Override
        void render(GuiGraphics g, net.minecraft.client.gui.Font font, int mx, int my) {
            boolean active = tab == target;
            boolean hov = contains(mx, my);
            int bg = active ? ACCENT_GLOW : (hov ? GLASS_CARD_HOVER : 0x261B1324);
            drawGlassRect(g, x, y, w, h, bg, active ? ACCENT : 0x24FFFFFF, active ? ACCENT : 0x18FFFFFF);
            if (active) {
                g.fill(x + 8, y + h - 2, x + w - 8, y + h - 1, ACCENT);
            }
            g.drawCenteredString(font, target.label, x + w / 2, y + 5, active ? TEXT_MAIN : TEXT_MUTED);
        }
    }

    private final class Toggle extends Control {
        final String label;
        final BooleanSupplier getter;
        final Consumer<Boolean> setter;

        Toggle(int x, int y, int w, int h, String label, BooleanSupplier getter, Consumer<Boolean> setter) {
            super(x, y, w, h);
            this.label = label;
            this.getter = getter;
            this.setter = setter;
        }

        @Override
        void onClick() {
            setter.accept(!getter.getAsBoolean());
            FuyukiConfig.get().markCustom();
            FuyukiConfig.save();
        }

        @Override
        void render(GuiGraphics g, net.minecraft.client.gui.Font font, int mx, int my) {
            boolean on = getter.getAsBoolean();
            boolean hov = contains(mx, my);
            drawGlassRect(g, x, y, w, h, hov ? GLASS_CARD_HOVER : GLASS_CARD,
                    hov ? 0x55FB7185 : 0x22FFFFFF, on ? 0x66FB7185 : 0x1CFFFFFF);

            g.drawString(font, label, x + 7, y + 7, on ? TEXT_MAIN : TEXT_MUTED, false);

            // Minimal pill toggle switch
            int sw = 24, sh = 10;
            int sx = x + w - sw - 6;
            int sy = y + (h - sh) / 2;
            g.fill(sx, sy, sx + sw, sy + sh, on ? CRIMSON : SWITCH_OFF);
            int knobX = on ? sx + sw - 9 : sx + 1;
            g.fill(knobX, sy + 1, knobX + 8, sy + sh - 1, on ? TEXT_MAIN : 0xFFCBD5E1);
        }
    }

    private final class Slider extends Control {
        final String label;
        final int min, max;
        final IntSupplier getter;
        final IntConsumer setter;

        Slider(int x, int y, int w, int h, String label, int min, int max, IntSupplier getter, IntConsumer setter) {
            super(x, y, w, h);
            this.label = label;
            this.min = min;
            this.max = max;
            this.getter = getter;
            this.setter = setter;
        }

        void applyFromMouse(int mx) {
            int barX = x + 6;
            int barW = w - 12;
            double ratio = Math.max(0.0, Math.min(1.0, (mx - barX) / (double) Math.max(1, barW)));
            int value = (int) Math.round(min + (max - min) * ratio);
            setter.accept(value);
            FuyukiConfig.get().markCustom();
        }

        @Override
        void render(GuiGraphics g, net.minecraft.client.gui.Font font, int mx, int my) {
            boolean hov = contains(mx, my) || activeSlider == this;
            drawGlassRect(g, x, y, w, h, hov ? GLASS_CARD_HOVER : GLASS_CARD,
                    hov ? 0x55FB7185 : 0x22FFFFFF, 0x22FFFFFF);

            int val = getter.getAsInt();
            double ratio = (val - min) / (double) Math.max(1, max - min);
            ratio = Math.max(0.0, Math.min(1.0, ratio));

            g.drawString(font, label, x + 7, y + 4, TEXT_MAIN, false);
            String vs = String.valueOf(val);
            g.drawString(font, vs, x + w - font.width(vs) - 7, y + 4, ACCENT, false);

            int bx = x + 6;
            int by = y + h - 6;
            int bw = w - 12;
            g.fill(bx, by, bx + bw, by + 3, 0x2EFFFFFF);
            int fillW = (int) Math.round(bw * ratio);
            g.fill(bx, by, bx + fillW, by + 3, ACCENT);
            int kx = Math.max(bx, Math.min(bx + bw - 3, bx + fillW - 1));
            g.fill(kx, by - 1, kx + 3, by + 4, TEXT_MAIN);
        }
    }

    private final class ActionPill extends Control {
        final String label;
        final boolean accent;
        final Runnable action;

        ActionPill(int x, int y, int w, int h, String label, boolean accent, Runnable action) {
            super(x, y, w, h);
            this.label = label;
            this.accent = accent;
            this.action = action;
        }

        @Override
        void onClick() {
            action.run();
        }

        @Override
        void render(GuiGraphics g, net.minecraft.client.gui.Font font, int mx, int my) {
            boolean hov = contains(mx, my);
            int bg = accent ? (hov ? 0xCCBE123C : 0x99E11D48) : (hov ? GLASS_CARD_HOVER : GLASS_CARD);
            drawGlassRect(g, x, y, w, h, bg, accent ? ACCENT : 0x33FFFFFF, accent ? ACCENT : 0x26FFFFFF);
            g.drawCenteredString(font, label, x + w / 2, y + (h - 8) / 2, TEXT_MAIN);
        }
    }
}
