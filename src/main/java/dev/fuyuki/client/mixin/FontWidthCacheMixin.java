package dev.fuyuki.client.mixin;

import dev.fuyuki.client.config.FuyukiConfig;
import net.minecraft.client.gui.Font;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Font.class)
public abstract class FontWidthCacheMixin {
    @Unique
    private static final int FUYUKI$SIZE = 1024;
    @Unique
    private static final int FUYUKI$MASK = FUYUKI$SIZE - 1;
    @Unique
    private final Object[] fuyuki$cache = new Object[FUYUKI$SIZE];

    @Inject(method = "width(Ljava/lang/String;)I", at = @At("HEAD"), cancellable = true)
    private void fuyuki$getCachedWidth(String text, CallbackInfoReturnable<Integer> cir) {
        if (!FuyukiConfig.get().fastFontCache || text == null || text.length() > 96) return;
        Object raw = fuyuki$cache[text.hashCode() & FUYUKI$MASK];
        if (raw instanceof Entry entry && entry.text.equals(text)) {
            cir.setReturnValue(entry.width);
        }
    }

    @Inject(method = "width(Ljava/lang/String;)I", at = @At("RETURN"))
    private void fuyuki$storeCachedWidth(String text, CallbackInfoReturnable<Integer> cir) {
        if (!FuyukiConfig.get().fastFontCache || text == null || text.length() > 96) return;
        fuyuki$cache[text.hashCode() & FUYUKI$MASK] = new Entry(text, cir.getReturnValueI());
    }

    private record Entry(String text, int width) {}
}
