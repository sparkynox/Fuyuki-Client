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
    private enum Tab { PERF, TRASH, HUD }

    private static final int BG_TOP = 0xD80B1220;
    private static final int BG_BOTTOM = 0xE80F172A;
    private static final int PANEL_BG = 0x99111C30;
    private static final int ACCENT = 0xFF7DD3FC;
    private static final int TEXT_MAIN = 0xFFE2E8F0;
    private static final int TEXT_MUTED = 0xFF94A3B8;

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
        int tabW = 92;
        int tabGap = 6;
        int tabStart = center - ((tabW * 3 + tabGap * 2) / 2);
        addRenderableWidget(Button.builder(tabLabel("Performance", Tab.PERF), b -> switchTab(Tab.PERF))
                .bounds(tabStart, 34, tabW, 20).build());
        addRenderableWidget(Button.builder(tabLabel("Trash Filter", Tab.TRASH), b -> switchTab(Tab.TRASH))
                .bounds(tabStart + tabW + tabGap, 34, tabW, 20).build());
        addRenderableWidget(Button.builder(tabLabel("HUD & Tools", Tab.HUD), b -> switchTab(Tab.HUD))
                .bounds(tabStart + (tabW + tabGap) * 2, 34, tabW, 20).build());

        // Grid for current tab
        int colW = 166;
        int colGap = 10;
        int left = center - colW - (colGap / 2);
        int right = center + (colGap / 2);
        int y = 66;
        int step = 24;

        switch (tab) {
            case PERF -> {
                addToggle(left, y, colW, "Fast Math", () -> cfg.fastMath, v -> cfg.fastMath = v);
                addToggle(right, y, colW, "Cull Inner Leaves", () -> cfg.cullLeaves, v -> cfg.cullLeaves = v);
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

                addToggle(left, y, colW, "Entity Shadows", () -> cfg.entityShadows, v -> cfg.entityShadows = v);
                addToggle(right, y, colW, "Idle FPS Cap", () -> cfg.idleFpsLimit, v -> cfg.idleFpsLimit = v);
                y += step;

                addStepper(left, y, colW, "Unfocused FPS", 5, 60, 5, () -> cfg.unfocusedFps, v -> cfg.unfocusedFps = v);
                addRenderableWidget(Button.builder(
                        Component.literal("Preset: " + cfg.preset.label),
                        b -> {
                            Preset next = cfg.preset.nextStandard();
                            cfg.applyPreset(next);
                            FuyukiConfig.save();
                            rebuildWidgets();
                        }
                ).bounds(right, y, colW, 20).build());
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
                addToggle(right, y, colW, "Show Frame Time", () -> cfg.hudShowFrameTime, v -> cfg.hudShowFrameTime = v);
                y += step;

                addToggle(left, y, colW, "Show 1% Low", () -> cfg.hudShowOnePercentLow, v -> cfg.hudShowOnePercentLow = v);
                addToggle(right, y, colW, "Show RAM", () -> cfg.hudShowMemory, v -> cfg.hudShowMemory = v);
                y += step;

                addToggle(left, y, colW, "Show Cull Stats", () -> cfg.hudShowCullCounts, v -> cfg.hudShowCullCounts = v);
                addStepper(right, y, colW, "HUD X", 0, 240, 6, () -> cfg.hudX, v -> cfg.hudX = v);
                y += step;

                addStepper(left, y, colW, "HUD Y", 0, 240, 6, () -> cfg.hudY, v -> cfg.hudY = v);
                addRenderableWidget(Button.builder(Component.literal("Trim Memory (GC)"), b -> {
                    System.gc();
                    flash("Memory cleanup requested");
                }).bounds(right, y, colW, 20).build());
                y += step;

                addRenderableWidget(Button.builder(Component.literal("Apply Pojav/Potato"), b -> {
                    cfg.applyPreset(Preset.POTATO);
                    FuyukiConfig.save();
                    flash("Applied Pojav / Potato preset");
                    rebuildWidgets();
                }).bounds(left, y, colW, 20).build());

                addRenderableWidget(Button.builder(Component.literal("Reset Vanilla"), b -> {
                    cfg.applyPreset(Preset.VANILLA);
                    FuyukiConfig.save();
                    flash("Reset to Vanilla preset");
                    rebuildWidgets();
                }).bounds(right, y, colW, 20).build());
            }
        }

        // Bottom Done button
        addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
                .bounds(center - 60, this.height - 30, 120, 20).build());
    }

    private Component tabLabel(String name, Tab target) {
        return Component.literal(tab == target ? "> " + name + " <" : name);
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
        // Flat gradient background — zero blur shader overhead on low-end PCs and Pojav.
        graphics.fillGradient(0, 0, this.width, this.height, BG_TOP, BG_BOTTOM);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics, mouseX, mouseY, partialTick);

        int panelW = 362;
        int panelX = (this.width - panelW) / 2;
        graphics.fill(panelX, 58, panelX + panelW, 214, PANEL_BG);
        graphics.fill(panelX, 58, panelX + panelW, 59, ACCENT);
        graphics.fill(panelX, 213, panelX + panelW, 214, 0x667DD3FC);

        graphics.drawCenteredString(this.font, "Fuyuki Client v" + FuyukiClient.VERSION, this.width / 2, 10, TEXT_MAIN);
        String env = PlatformInfo.isMobileLauncher() ? "Mobile / Pojav Mode" : "Desktop Mode";
        String compatNote = Compat.hasAnyOverlap() ? "  |  Compat: " + Compat.summary() : "";
        graphics.drawCenteredString(this.font, env + compatNote, this.width / 2, 22, TEXT_MUTED);

        if (!flashMsg.isEmpty() && System.nanoTime() < flashUntilNs) {
            graphics.drawCenteredString(this.font, flashMsg, this.width / 2, this.height - 46, ACCENT);
        } else {
            graphics.drawCenteredString(this.font, "Right Shift opens this menu  |  Pure client-side", this.width / 2, this.height - 46, TEXT_MUTED);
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
