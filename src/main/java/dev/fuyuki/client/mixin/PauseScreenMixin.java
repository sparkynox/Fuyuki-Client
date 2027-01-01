package dev.fuyuki.client.mixin;

import dev.fuyuki.client.hud.FuyukiHud;
import dev.fuyuki.client.ui.FuyukiScreen;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PauseScreen.class)
public abstract class PauseScreenMixin extends Screen {
    protected PauseScreenMixin(Component title) {
        super(title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void fuyuki$addPauseButton(CallbackInfo ci) {
        this.addRenderableWidget(
                Button.builder(Component.literal("Fuyuki Client"), b -> {
                    FuyukiHud.resetDragState();
                    if (this.minecraft != null) {
                        this.minecraft.setScreen(new FuyukiScreen(this));
                    }
                }).bounds(this.width - 96, 6, 90, 20).build()
        );
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void fuyuki$renderDraggableHud(GuiGraphics graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        FuyukiHud.renderAndDragOnPause(graphics, this.width, this.height, mouseX, mouseY);
    }

    @Override
    public void removed() {
        FuyukiHud.resetDragState();
        super.removed();
    }
}
