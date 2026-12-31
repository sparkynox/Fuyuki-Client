package dev.fuyuki.client.mixin;

import dev.fuyuki.client.ui.FuyukiScreen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.client.gui.screens.options.VideoSettingsScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(OptionsSubScreen.class)
public abstract class VideoSettingsScreenMixin extends Screen {
    protected VideoSettingsScreenMixin(Component title) {
        super(title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void fuyuki$addVideoButton(CallbackInfo ci) {
        if (!((Object) this instanceof VideoSettingsScreen)) return;
        this.addRenderableWidget(
                Button.builder(Component.literal("Fuyuki..."), b -> {
                    if (this.minecraft != null) {
                        this.minecraft.setScreen(new FuyukiScreen(this));
                    }
                }).bounds(this.width - 78, 6, 72, 20).build()
        );
    }
}
