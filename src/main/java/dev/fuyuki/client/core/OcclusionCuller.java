package dev.fuyuki.client.core;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Budgeted fail-open voxel ray-march occlusion culler.
 * Uses 5-point bounding-box sampling, <=0.85-block step size, and always fails open
 * (returns visible) when the per-frame ray budget is exhausted so entities never stay stuck hidden.
 */
public final class OcclusionCuller {
    private static final int CACHE_SIZE = 1024;
    private static final int CACHE_MASK = CACHE_SIZE - 1;
    private static final long TTL_NS = 100_000_000L;
    private static final int MAX_RAYS_PER_FRAME = 6;
    private static final double MIN_CULL_DIST_SQ = 25.0;
    private static final double MAX_RAY_DIST = 52.0;

    private static final long[] KEYS = new long[CACHE_SIZE];
    private static final long[] EXPIRES = new long[CACHE_SIZE];
    private static final byte[] HIDDEN = new byte[CACHE_SIZE];
    private static final BlockPos.MutableBlockPos CURSOR = new BlockPos.MutableBlockPos();

    private static int raysLeftThisFrame = MAX_RAYS_PER_FRAME;
    private static ClientLevel lastLevel;

    private OcclusionCuller() {}

    public static void beginFrame() {
        raysLeftThisFrame = MAX_RAYS_PER_FRAME;
    }

    public static void clearCache() {
        for (int i = 0; i < CACHE_SIZE; i++) {
            EXPIRES[i] = 0L;
            HIDDEN[i] = 0;
        }
    }

    public static boolean isEntityHidden(Entity entity, double camX, double camY, double camZ) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return false;
        syncLevel(level);

        double dx = entity.getX() - camX;
        double dy = (entity.getY() + entity.getBbHeight() * 0.5) - camY;
        double dz = entity.getZ() - camZ;
        double distSq = dx * dx + dy * dy + dz * dz;
        if (distSq < MIN_CULL_DIST_SQ || distSq > MAX_RAY_DIST * MAX_RAY_DIST) return false;

        long key = ((long) entity.getId() & 0xFFFFFFFFL) | (1L << 62);
        long now = System.nanoTime();
        int slot = mix(key) & CACHE_MASK;
        if (KEYS[slot] == key && now < EXPIRES[slot]) {
            return HIDDEN[slot] == 1;
        }
        // Fail open when budget is spent so a peeking mob never stays stuck invisible.
        if (raysLeftThisFrame <= 0) {
            return false;
        }
        raysLeftThisFrame--;

        AABB box = entity.getBoundingBox();
        double cx = (box.minX + box.maxX) * 0.5;
        double cy = (box.minY + box.maxY) * 0.5;
        double cz = (box.minZ + box.maxZ) * 0.5;

        // 5-point bounding-box test (center, top, bottom, and opposite side corners).
        boolean hidden = isBlocked(level, camX, camY, camZ, cx, cy, cz)
                && isBlocked(level, camX, camY, camZ, cx, box.maxY - 0.08, cz)
                && isBlocked(level, camX, camY, camZ, cx, box.minY + 0.1, cz)
                && isBlocked(level, camX, camY, camZ, box.minX + 0.05, cy, box.minZ + 0.05)
                && isBlocked(level, camX, camY, camZ, box.maxX - 0.05, cy, box.maxZ - 0.05);

        KEYS[slot] = key;
        EXPIRES[slot] = now + TTL_NS;
        HIDDEN[slot] = (byte) (hidden ? 1 : 0);
        return hidden;
    }

    public static boolean isBlockEntityHidden(BlockPos pos, Vec3 camPos) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return false;
        syncLevel(level);

        double tx = pos.getX() + 0.5;
        double ty = pos.getY() + 0.5;
        double tz = pos.getZ() + 0.5;
        double dx = tx - camPos.x;
        double dy = ty - camPos.y;
        double dz = tz - camPos.z;
        double distSq = dx * dx + dy * dy + dz * dz;
        if (distSq < MIN_CULL_DIST_SQ || distSq > MAX_RAY_DIST * MAX_RAY_DIST) return false;

        long key = pos.asLong();
        long now = System.nanoTime();
        int slot = mix(key) & CACHE_MASK;
        if (KEYS[slot] == key && now < EXPIRES[slot]) {
            return HIDDEN[slot] == 1;
        }
        if (raysLeftThisFrame <= 0) {
            return false;
        }
        raysLeftThisFrame--;

        boolean hidden = isBlocked(level, camPos.x, camPos.y, camPos.z, tx, ty, tz)
                && isBlocked(level, camPos.x, camPos.y, camPos.z, tx, pos.getY() + 0.92, tz)
                && isBlocked(level, camPos.x, camPos.y, camPos.z, tx, pos.getY() + 0.08, tz)
                && isBlocked(level, camPos.x, camPos.y, camPos.z, pos.getX() + 0.08, ty, pos.getZ() + 0.08)
                && isBlocked(level, camPos.x, camPos.y, camPos.z, pos.getX() + 0.92, ty, pos.getZ() + 0.92);

        KEYS[slot] = key;
        EXPIRES[slot] = now + TTL_NS;
        HIDDEN[slot] = (byte) (hidden ? 1 : 0);
        return hidden;
    }

    private static void syncLevel(ClientLevel level) {
        if (level != lastLevel) {
            lastLevel = level;
            clearCache();
        }
    }

    private static boolean isBlocked(ClientLevel level, double x0, double y0, double z0, double x1, double y1, double z1) {
        double dx = x1 - x0;
        double dy = y1 - y0;
        double dz = z1 - z0;
        double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (len < 1.4) return false;

        // Guarantee step size <= 0.85 blocks so 1-block walls are never jumped over.
        int steps = Math.min(64, (int) Math.ceil(len / 0.85));
        double inv = 1.0 / steps;
        double sx = dx * inv;
        double sy = dy * inv;
        double sz = dz * inv;

        int targetX = floor(x1);
        int targetY = floor(y1);
        int targetZ = floor(z1);

        int prevX = Integer.MIN_VALUE;
        int prevY = Integer.MIN_VALUE;
        int prevZ = Integer.MIN_VALUE;

        for (int i = 1; i < steps; i++) {
            int bx = floor(x0 + sx * i);
            int by = floor(y0 + sy * i);
            int bz = floor(z0 + sz * i);
            if (bx == targetX && by == targetY && bz == targetZ) return false;
            if (bx == prevX && by == prevY && bz == prevZ) continue;
            prevX = bx;
            prevY = by;
            prevZ = bz;

            CURSOR.set(bx, by, bz);
            if (!level.hasChunkAt(CURSOR)) return false;
            BlockState state = level.getBlockState(CURSOR);
            if (state.isAir()) continue;
            //? if >=1.21.2 {
            /*if (state.isSolidRender()) return true;
            *///?} else {
            if (state.isSolidRender(level, CURSOR)) return true;
            //?}
        }
        return false;
    }

    private static int floor(double v) {
        int i = (int) v;
        return v < i ? i - 1 : i;
    }

    private static int mix(long z) {
        z = (z ^ (z >>> 30)) * 0xbf58476d1ce4e5b9L;
        z = (z ^ (z >>> 27)) * 0x94d049bb133111ebL;
        return (int) (z ^ (z >>> 31));
    }
}
