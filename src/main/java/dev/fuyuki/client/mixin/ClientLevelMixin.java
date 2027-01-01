package dev.fuyuki.client.mixin;

import dev.fuyuki.client.config.FuyukiConfig;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientLevel.class)
public abstract class ClientLevelMixin {
    @Unique
    private int fuyuki$animStep;

    @Inject(method = "doAnimateTick", at = @At("HEAD"), cancellable = true)
    private void fuyuki$throttleAnimateTick(
            int bx, int by, int bz, int range, RandomSource random, Block block, BlockPos.MutableBlockPos pos,
            CallbackInfo ci
    ) {
        FuyukiConfig cfg = FuyukiConfig.get();
        if (cfg.disableAnimations) {
            ci.cancel();
            return;
        }
        if (!cfg.throttleAnimateTicks) return;
        // Skip 3 out of 4 random ambient block checks — large CPU win in busy bases.
        if ((fuyuki$animStep++ & 3) != 0) {
            ci.cancel();
        }
    }
}
