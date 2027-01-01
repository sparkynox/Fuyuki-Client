package dev.fuyuki.client.mixin;

import dev.fuyuki.client.config.FuyukiConfig;
import net.minecraft.client.gui.Font;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.concurrent.ConcurrentHashMap;

@Mixin(Font.class)
public abstract class FontWidthCacheMixin {
    @Unique
    private static final int FUYUKI$MAX_CACHE = 2048;
    @Unique
    private final ConcurrentHashMap<String, Integer> fuyuki$widthCache = new ConcurrentHashMap<>(256);

    @Inject(method = "width(Ljava/lang/String;)I", at = @At("HEAD"), cancellable = true)
    private void fuyuki$getCachedWidth(String text, CallbackInfoReturnable<Integer> cir) {
        if (!FuyukiConfig.get().fastFontCache || text == null || text.length() > 96) return;
        Integer cached = fuyuki$widthCache.get(text);
        if (cached != null) {
            cir.setReturnValue(cached);
        }
    }

    @Inject(method = "width(Ljava/lang/String;)I", at = @At("RETURN"))
    private void fuyuki$storeCachedWidth(String text, CallbackInfoReturnable<Integer> cir) {
        if (!FuyukiConfig.get().fastFontCache || text == null || text.length() > 96) return;
        if (fuyuki$widthCache.size() >= FUYUKI$MAX_CACHE) {
            fuyuki$widthCache.clear();
        }
        fuyuki$widthCache.put(text, cir.getReturnValueI());
    }
}
