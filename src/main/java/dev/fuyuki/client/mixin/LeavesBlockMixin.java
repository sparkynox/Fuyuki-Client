package dev.fuyuki.client.mixin;

import dev.fuyuki.client.config.FuyukiConfig;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockBehaviour.class)
public abstract class LeavesBlockMixin {
    @Inject(method = "skipRendering", at = @At("HEAD"), cancellable = true)
    private void fuyuki$cullInnerLeaves(
            BlockState state, BlockState adjacentState, Direction direction,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (!FuyukiConfig.get().cullLeaves) return;
        Block self = state.getBlock();
        if (self instanceof LeavesBlock && adjacentState.getBlock() instanceof LeavesBlock) {
            cir.setReturnValue(true);
        }
    }
}
