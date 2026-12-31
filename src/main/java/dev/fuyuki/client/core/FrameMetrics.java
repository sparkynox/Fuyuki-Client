package dev.fuyuki.client.core;

import java.util.Arrays;

public final class FrameMetrics {
    private static final int SAMPLE_SIZE = 120;
    private static final long[] FRAME_TIMES_NS = new long[SAMPLE_SIZE];
    private static final long[] SORT_BUFFER = new long[SAMPLE_SIZE];

    private static int cursor;
    private static int count;
    private static long lastFrameNs;

    private static int frameAccum;
    private static long lastStatUpdateNs;

    private static int entitiesCulledTick;
    private static int entitiesDrawnTick;
    private static int blockEntitiesCulledTick;
    private static int blockEntitiesDrawnTick;

    // Cached display snapshot refreshed every ~250ms to avoid per-frame allocations.
    public static int fps;
    public static int onePercentLowFps;
    public static float avgFrameMs;
    public static int memUsedMb;
    public static int memMaxMb;
    public static int lastEntitiesCulled;
    public static int lastEntitiesDrawn;
    public static int lastBeCulled;
    public static int lastBeDrawn;

    private FrameMetrics() {}

    public static void recordFrameStart() {
        long now = System.nanoTime();
        if (lastFrameNs != 0L) {
            long dt = now - lastFrameNs;
            if (dt > 0L && dt < 2_000_000_000L) {
                FRAME_TIMES_NS[cursor] = dt;
                cursor = (cursor + 1) % SAMPLE_SIZE;
                if (count < SAMPLE_SIZE) count++;
            }
        }
        lastFrameNs = now;
        frameAccum++;

        if (lastStatUpdateNs == 0L) {
            lastStatUpdateNs = now;
            return;
        }

        long elapsed = now - lastStatUpdateNs;
        if (elapsed >= 250_000_000L) {
            fps = (int) Math.round((frameAccum * 1_000_000_000.0) / elapsed);
            frameAccum = 0;
            lastStatUpdateNs = now;

            if (count > 0) {
                long sum = 0L;
                for (int i = 0; i < count; i++) {
                    sum += FRAME_TIMES_NS[i];
                    SORT_BUFFER[i] = FRAME_TIMES_NS[i];
                }
                avgFrameMs = (sum / (float) count) / 1_000_000.0F;

                Arrays.sort(SORT_BUFFER, 0, count);
                int idx99 = Math.min(count - 1, Math.max(0, (int) Math.ceil(count * 0.99) - 1));
                long worstNs = SORT_BUFFER[idx99];
                onePercentLowFps = worstNs > 0L ? (int) Math.round(1_000_000_000.0 / worstNs) : fps;
            }

            Runtime rt = Runtime.getRuntime();
            memMaxMb = (int) (rt.maxMemory() / (1024L * 1024L));
            memUsedMb = (int) ((rt.totalMemory() - rt.freeMemory()) / (1024L * 1024L));

            lastEntitiesCulled = entitiesCulledTick;
            lastEntitiesDrawn = entitiesDrawnTick;
            lastBeCulled = blockEntitiesCulledTick;
            lastBeDrawn = blockEntitiesDrawnTick;
        }

        entitiesCulledTick = 0;
        entitiesDrawnTick = 0;
        blockEntitiesCulledTick = 0;
        blockEntitiesDrawnTick = 0;
    }

    public static void markEntityDrawn() {
        entitiesDrawnTick++;
    }

    public static void markEntityCulled() {
        entitiesCulledTick++;
    }

    public static void markBlockEntityDrawn() {
        blockEntitiesDrawnTick++;
    }

    public static void markBlockEntityCulled() {
        blockEntitiesCulledTick++;
    }
}
