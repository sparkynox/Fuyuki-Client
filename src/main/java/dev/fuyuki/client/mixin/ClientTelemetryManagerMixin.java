package dev.fuyuki.client.mixin;

import dev.fuyuki.client.config.FuyukiConfig;
import net.minecraft.client.telemetry.ClientTelemetryManager;
import net.minecraft.client.telemetry.TelemetryEventSender;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientTelemetryManager.class)
public abstract class ClientTelemetryManagerMixin {
    @Inject(method = "createEventSender", at = @At("HEAD"), cancellable = true)
    private void fuyuki$disableTelemetry(CallbackInfoReturnable<TelemetryEventSender> cir) {
        if (FuyukiConfig.get().disableTelemetry) {
            cir.setReturnValue(TelemetryEventSender.DISABLED);
        }
    }
}
