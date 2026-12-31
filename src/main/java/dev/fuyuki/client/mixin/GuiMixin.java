package dev.fuyuki.client.mixin;

import dev.fuyuki.client.hud.FuyukiHud;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public abstract class GuiMixin {
    @Inject(method = "render", at = @At("TAIL"))
    private void fuyuki$renderHud(GuiGraphics graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        FuyukiHud.render(graphics);
    }
}
