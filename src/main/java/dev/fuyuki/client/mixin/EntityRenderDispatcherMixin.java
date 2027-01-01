package dev.fuyuki.client.mixin;

import dev.fuyuki.client.config.FuyukiConfig;
import dev.fuyuki.client.core.Compat;
import dev.fuyuki.client.core.FrameMetrics;
import dev.fuyuki.client.core.OcclusionCuller;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderDispatcher.class)
public abstract class EntityRenderDispatcherMixin {
    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    private <E extends Entity> void fuyuki$cullEntity(
            E entity, Frustum frustum, double camX, double camY, double camZ,
            CallbackInfoReturnable<Boolean> cir
    ) {
        FuyukiConfig cfg = FuyukiConfig.get();
        boolean isPlayer = entity instanceof Player;
        boolean isBoss = entity instanceof EnderDragon || entity instanceof WitherBoss;

        if (cfg.entityDistanceCull && !isPlayer && !isBoss) {
            double maxDist = fuyuki$limitFor(entity, cfg);
            double dx = entity.getX() - camX;
            double dy = entity.getY() - camY;
            double dz = entity.getZ() - camZ;
            if (dx * dx + dy * dy + dz * dz > maxDist * maxDist) {
                FrameMetrics.markEntityCulled();
                cir.setReturnValue(false);
                return;
            }
        }

        if (cfg.occlusionCull && !Compat.entityCulling && !isBoss && (!isPlayer || cfg.cullPlayersBehindWalls)) {
            if (OcclusionCuller.isEntityHidden(entity, camX, camY, camZ)) {
                FrameMetrics.markEntityOccluded();
                cir.setReturnValue(false);
                return;
            }
        }

        FrameMetrics.markEntityDrawn();
    }

    @Unique
    private static double fuyuki$limitFor(Entity entity, FuyukiConfig cfg) {
        if (entity instanceof Display) {
            return dev.fuyuki.client.core.DynamicStabilizer.effectiveDistance(cfg.displayMaxDistance);
        }
        if (entity instanceof ItemEntity || entity instanceof ExperienceOrb) {
            return dev.fuyuki.client.core.DynamicStabilizer.effectiveDistance(cfg.itemEntityMaxDistance);
        }
        if (entity instanceof ArmorStand || entity instanceof ItemFrame) {
            return dev.fuyuki.client.core.DynamicStabilizer.effectiveDistance(cfg.armorStandMaxDistance);
        }
        return dev.fuyuki.client.core.DynamicStabilizer.effectiveDistance(cfg.entityMaxDistance);
    }
}
