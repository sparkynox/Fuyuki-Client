package dev.fuyuki.client.ui;

import dev.fuyuki.client.FuyukiClient;
import dev.fuyuki.client.config.FuyukiConfig;
import dev.fuyuki.client.config.Preset;
import dev.fuyuki.client.core.Compat;
import dev.fuyuki.client.core.PlatformInfo;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

public final class FuyukiScreen extends Screen {
    private enum Tab { PERF, CULL, TRASH, HUD }

    private static final int BG_TOP = 0xDE0E0913;
    private static final int BG_BOTTOM = 0xEB1A101E;
    private static final int PANEL_BG = 0xAD140E1A;
    private static final int ACCENT = 0xFFFB7185;
    private static final int CRIMSON = 0xFFE11D48;
    private static final int TEXT_MAIN = 0xFFFCE7F3;
    private static final int TEXT_MUTED = 0xFFB8A9BA;

    private final Screen parent;
    private Tab tab = Tab.PERF;
    private String flashMsg = "";
    private long flashUntilNs;

    public FuyukiScreen(Screen parent) {
        super(Component.literal("Fuyuki Client"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        FuyukiConfig cfg = FuyukiConfig.get();
        int center = this.width / 2;

        // Top tabs
        int tabW = 84;
        int tabGap = 6;
        int tabStart = center - ((tabW * 4 + tabGap * 3) / 2);
        addRenderableWidget(Button.builder(tabLabel("Perf", Tab.PERF), b -> switchTab(Tab.PERF))
                .bounds(tabStart, 46, tabW, 20).build());
        addRenderableWidget(Button.builder(tabLabel("Culling", Tab.CULL), b -> switchTab(Tab.CULL))
                .bounds(tabStart + tabW + tabGap, 46, tabW, 20).build());
        addRenderableWidget(Button.builder(tabLabel("Trash", Tab.TRASH), b -> switchTab(Tab.TRASH))
                .bounds(tabStart + (tabW + tabGap) * 2, 46, tabW, 20).build());
        addRenderableWidget(Button.builder(tabLabel("HUD", Tab.HUD), b -> switchTab(Tab.HUD))
                .bounds(tabStart + (tabW + tabGap) * 3, 46, tabW, 20).build());

        int colW = 166;
        int colGap = 10;
        int left = center - colW - (colGap / 2);
        int right = center + (colGap / 2);
        int y = 78;
        int step = 24;

        switch (tab) {
            case PERF -> {
                addToggle(left, y, colW, "Fast Math", () -> cfg.fastMath, v -> cfg.fastMath = v);
                addToggle(right, y, colW, "Font Width Cache", () -> cfg.fastFontCache, v -> cfg.fastFontCache = v);
                y += step;

                addToggle(left, y, colW, "Cull Inner Leaves", () -> cfg.cullLeaves, v -> cfg.cullLeaves = v);
                addToggle(right, y, colW, "Entity Shadows", () -> cfg.entityShadows, v -> cfg.entityShadows = v);
                y += step;

                addToggle(left, y, colW, "Disable Glint", () -> cfg.disableGlint, v -> cfg.disableGlint = v);
                addToggle(right, y, colW, "Throttle AnimTick", () -> cfg.throttleAnimateTicks, v -> cfg.throttleAnimateTicks = v);
                y += step;

                addToggle(left, y, colW, "Idle FPS Cap", () -> cfg.idleFpsLimit, v -> cfg.idleFpsLimit = v);
                addStepper(right, y, colW, "Unfocused FPS", 5, 60, 5, () -> cfg.unfocusedFps, v -> cfg.unfocusedFps = v);
                y += step;

                addRenderableWidget(Button.builder(
                        Component.literal("Preset: " + cfg.preset.label),
                        b -> {
                            cfg.applyPreset(cfg.preset.nextStandard());
                            FuyukiConfig.save();
                            rebuildWidgets();
                        }
                ).bounds(left, y, colW, 20).build());

                addRenderableWidget(Button.builder(Component.literal("Trim Memory (GC)"), b -> {
                    System.gc();
                    flash("Memory trim requested");
                }).bounds(right, y, colW, 20).build());
            }
            case CULL -> {
                addToggle(left, y, colW, "Wall Occlusion", () -> cfg.occlusionCull, v -> cfg.occlusionCull = v);
                addToggle(right, y, colW, "Occlude Players", () -> cfg.cullPlayersBehindWalls, v -> cfg.cullPlayersBehindWalls = v);
                y += step;

                addToggle(left, y, colW, "Entity Cull", () -> cfg.entityDistanceCull, v -> cfg.entityDistanceCull = v);
                addStepper(right, y, colW, "Entity Dist", 12, 160, 8, () -> cfg.entityMaxDistance, v -> cfg.entityMaxDistance = v);
                y += step;

                addStepper(left, y, colW, "Item Dist", 6, 96, 6, () -> cfg.itemEntityMaxDistance, v -> cfg.itemEntityMaxDistance = v);
                addStepper(right, y, colW, "Stand Dist", 8, 96, 8, () -> cfg.armorStandMaxDistance, v -> cfg.armorStandMaxDistance = v);
                y += step;

                addToggle(left, y, colW, "BlockEntity Cull", () -> cfg.blockEntityDistanceCull, v -> cfg.blockEntityDistanceCull = v);
                addStepper(right, y, colW, "BE Dist", 12, 160, 8, () -> cfg.blockEntityMaxDistance, v -> cfg.blockEntityMaxDistance = v);
                y += step;

                addToggle(left, y, colW, "Sign Text Cull", () -> cfg.signTextCull, v -> cfg.signTextCull = v);
                addStepper(right, y, colW, "Sign Dist", 4, 64, 4, () -> cfg.signTextMaxDistance, v -> cfg.signTextMaxDistance = v);
                y += step;

                addToggle(left, y, colW, "Hide Beacon Beam", () -> cfg.hideBeaconBeams, v -> cfg.hideBeaconBeams = v);
                addRenderableWidget(Button.builder(Component.literal("Apply Pojav/Potato"), b -> {
                    cfg.applyPreset(Preset.POTATO);
                    FuyukiConfig.save();
                    flash("Pojav / Potato preset active");
                    rebuildWidgets();
                }).bounds(right, y, colW, 20).build());
            }
            case TRASH -> {
                addStepper(left, y, colW, "Max Particles", 0, 2000, 100, () -> cfg.maxParticles, v -> cfg.maxParticles = v);
                addToggle(right, y, colW, "Terrain Fog Off", () -> cfg.disableTerrainFog, v -> cfg.disableTerrainFog = v);
                y += step;

                addToggle(left, y, colW, "Drop Weather Fx", () -> cfg.dropWeatherParticles, v -> cfg.dropWeatherParticles = v);
                addToggle(right, y, colW, "Drop Smoke Fx", () -> cfg.dropSmokeParticles, v -> cfg.dropSmokeParticles = v);
                y += step;

                addToggle(left, y, colW, "Drop Ambient Fx", () -> cfg.dropAmbientParticles, v -> cfg.dropAmbientParticles = v);
                addToggle(right, y, colW, "Drop Break Fx", () -> cfg.dropBreakParticles, v -> cfg.dropBreakParticles = v);
                y += step;

                addToggle(left, y, colW, "Drop Explosion Fx", () -> cfg.dropExplosionParticles, v -> cfg.dropExplosionParticles = v);
                addToggle(right, y, colW, "Hide Rain/Snow", () -> cfg.disableWeatherRender, v -> cfg.disableWeatherRender = v);
                y += step;

                addToggle(left, y, colW, "Hide Clouds", () -> cfg.disableClouds, v -> cfg.disableClouds = v);
                addToggle(right, y, colW, "Hide Sky Stars", () -> cfg.disableSkyExtras, v -> cfg.disableSkyExtras = v);
                y += step;

                addToggle(left, y, colW, "No Telemetry", () -> cfg.disableTelemetry, v -> cfg.disableTelemetry = v);
                addToggle(right, y, colW, "No Spam Toasts", () -> cfg.disableRecipeToasts, v -> {
                    cfg.disableRecipeToasts = v;
                    cfg.disableTutorialToasts = v;
                });
            }
            case HUD -> {
                addToggle(left, y, colW, "Show HUD", () -> cfg.showHud, v -> cfg.showHud = v);
                addToggle(right, y, colW, "Real-Time FPS", () -> cfg.hudRealTimeFps, v -> cfg.hudRealTimeFps = v);
                y += step;

                addToggle(left, y, colW, "HUD PNG Icon", () -> cfg.hudShowIcon, v -> cfg.hudShowIcon = v);
                addToggle(right, y, colW, "Show Frame Time", () -> cfg.hudShowFrameTime, v -> cfg.hudShowFrameTime = v);
                y += step;

                addToggle(left, y, colW, "Show 1% Low", () -> cfg.hudShowOnePercentLow, v -> cfg.hudShowOnePercentLow = v);
                addToggle(right, y, colW, "Show RAM", () -> cfg.hudShowMemory, v -> cfg.hudShowMemory = v);
                y += step;

                addToggle(left, y, colW, "Show Cull/Occ", () -> cfg.hudShowCullCounts, v -> cfg.hudShowCullCounts = v);
                addRenderableWidget(Button.builder(Component.literal("Reset HUD Corner"), b -> {
                    cfg.hudX = 6;
                    cfg.hudY = 6;
                    FuyukiConfig.save();
                    flash("HUD moved back to top-left");
                }).bounds(right, y, colW, 20).build());
                y += step;

                addRenderableWidget(Button.builder(Component.literal("Reset Vanilla"), b -> {
                    cfg.applyPreset(Preset.VANILLA);
                    FuyukiConfig.save();
                    flash("Reset to Vanilla preset");
                    rebuildWidgets();
                }).bounds(left, y, colW, 20).build());

                addRenderableWidget(Button.builder(Component.literal("Competitive PvP"), b -> {
                    cfg.applyPreset(Preset.COMPETITIVE);
                    FuyukiConfig.save();
                    flash("Competitive preset active");
                    rebuildWidgets();
                }).bounds(right, y, colW, 20).build());
            }
        }

        addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
                .bounds(center - 60, this.height - 28, 120, 20).build());
    }

    private Component tabLabel(String name, Tab target) {
        return Component.literal(tab == target ? "• " + name + " •" : name);
    }

    private void switchTab(Tab next) {
        if (this.tab == next) return;
        this.tab = next;
        rebuildWidgets();
    }

    private void addToggle(int x, int y, int w, String label, BooleanSupplier getter, Consumer<Boolean> setter) {
        addRenderableWidget(Button.builder(toggleText(label, getter.getAsBoolean()), btn -> {
            boolean next = !getter.getAsBoolean();
            setter.accept(next);
            FuyukiConfig.get().markCustom();
            FuyukiConfig.save();
            btn.setMessage(toggleText(label, next));
        }).bounds(x, y, w, 20).build());
    }

    private void addStepper(int x, int y, int w, String label, int min, int max, int step,
                            IntSupplier getter, IntConsumer setter) {
        addRenderableWidget(Button.builder(Component.literal(label + ": " + getter.getAsInt()), btn -> {
            int next = getter.getAsInt() + step;
            if (next > max) next = min;
            setter.accept(next);
            FuyukiConfig.get().markCustom();
            FuyukiConfig.save();
            btn.setMessage(Component.literal(label + ": " + next));
        }).bounds(x, y, w, 20).build());
    }

    private static Component toggleText(String label, boolean on) {
        return Component.literal(label + ": " + (on ? "ON" : "OFF"));
    }

    private void flash(String msg) {
        flashMsg = msg;
        flashUntilNs = System.nanoTime() + 2_500_000_000L;
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fillGradient(0, 0, this.width, this.height, BG_TOP, BG_BOTTOM);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics, mouseX, mouseY, partialTick);

        int panelW = 364;
        int panelX = (this.width - panelW) / 2;
        graphics.fill(panelX, 70, panelX + panelW, 226, PANEL_BG);
        graphics.fill(panelX, 70, panelX + panelW, 71, ACCENT);
        graphics.fill(panelX, 225, panelX + panelW, 226, CRIMSON);

        // Header mascot badge PNG + sakura icons
        int headerLeft = this.width / 2 - 126;
        UiAssets.drawTexture(graphics, UiAssets.MASCOT_BADGE, headerLeft, 6, 34, 34);
        UiAssets.drawTexture(graphics, UiAssets.SAKURA_ICON, this.width / 2 + 112, 11, 14, 14);

        graphics.drawString(this.font, "Fuyuki Client v" + FuyukiClient.VERSION, headerLeft + 42, 12, TEXT_MAIN, false);
        String env = PlatformInfo.isMobileLauncher() ? "Mobile / Pojav Mode" : "Desktop Mode";
        String compatNote = Compat.hasAnyOverlap() ? " | Compat: " + Compat.summary() : "";
        graphics.drawString(this.font, env + compatNote, headerLeft + 42, 24, TEXT_MUTED, false);

        if (!flashMsg.isEmpty() && System.nanoTime() < flashUntilNs) {
            graphics.drawCenteredString(this.font, flashMsg, this.width / 2, this.height - 42, ACCENT);
        } else {
            graphics.drawCenteredString(this.font, "Press Esc in-game to drag FPS HUD  |  Right Shift menu", this.width / 2, this.height - 42, TEXT_MUTED);
        }

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public void onClose() {
        FuyukiConfig.save();
        if (this.minecraft != null) {
            this.minecraft.setScreen(parent);
        }
    }
}
