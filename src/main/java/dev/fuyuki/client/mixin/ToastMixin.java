package dev.fuyuki.client.mixin;

import dev.fuyuki.client.config.FuyukiConfig;
import net.minecraft.client.gui.components.toasts.RecipeToast;
import net.minecraft.client.gui.components.toasts.Toast;
//? if >=1.21.2 {
/*import net.minecraft.client.gui.components.toasts.ToastManager;
*///?} else {
import net.minecraft.client.gui.components.toasts.ToastComponent;
//?}
import net.minecraft.client.gui.components.toasts.TutorialToast;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if >=1.21.2 {
/*@Mixin(ToastManager.class)
*///?} else {
@Mixin(ToastComponent.class)
//?}
public abstract class ToastMixin {
    @Inject(method = "addToast", at = @At("HEAD"), cancellable = true)
    private void fuyuki$dropSpamToasts(Toast toast, CallbackInfo ci) {
        FuyukiConfig cfg = FuyukiConfig.get();
        if (cfg.disableTutorialToasts && toast instanceof TutorialToast) {
            ci.cancel();
            return;
        }
        if (cfg.disableRecipeToasts && toast instanceof RecipeToast) {
            ci.cancel();
        }
    }
}
