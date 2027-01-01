package dev.fuyuki.client.mixin;

import dev.fuyuki.client.config.FuyukiConfig;
import dev.fuyuki.client.core.LazyLunoEngine;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(OptionInstance.class)
public abstract class OptionInstanceGammaMixin {
    @Inject(method = "get", at = @At("HEAD"), cancellable = true)
    private void fuyuki$fullBrightGamma(CallbackInfoReturnable<Object> cir) {
        if (!LazyLunoEngine.inLightUpdate || !FuyukiConfig.get().fullBright) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc != null && mc.options != null && (Object) this == mc.options.gamma()) {
            cir.setReturnValue(15.0D);
        }
    }
}
