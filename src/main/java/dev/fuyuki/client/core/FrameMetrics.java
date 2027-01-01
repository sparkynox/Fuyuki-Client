package dev.fuyuki.client.core;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;

import java.util.Arrays;

public final class FrameMetrics {
    private static final int SAMPLE_SIZE = 120;
    private static final long[] FRAME_TIMES_NS = new long[SAMPLE_SIZE];
    private static final long[] SORT_BUFFER = new long[SAMPLE_SIZE];

    private static int cursor;
    private static int count;
    private static long lastFrameNs;
    private static double smoothedFrameMs = 16.6;

    private static int frameAccum;
    private static long lastStatUpdateNs;
    private static long lastPingUpdateNs;

    private static int entitiesCulledTick;
    private static int entitiesOccludedTick;
    private static int entitiesDrawnTick;
    private static int blockEntitiesCulledTick;
    private static int blockEntitiesOccludedTick;
    private static int blockEntitiesDrawnTick;

    public static int realTimeFps;
    public static int fps;
    public static int onePercentLowFps;
    public static float avgFrameMs;
    public static int pingMs = -1; // -1 = singleplayer / unavailable
    public static int memUsedMb;
    public static int memMaxMb;
    public static int lastEntitiesCulled;
    public static int lastEntitiesOccluded;
    public static int lastEntitiesDrawn;
    public static int lastBeCulled;
    public static int lastBeOccluded;
    public static int lastBeDrawn;

    private FrameMetrics() {}

    public static void recordFrameStart() {
        OcclusionCuller.beginFrame();
        long now = System.nanoTime();
        if (lastFrameNs != 0L) {
            long dt = now - lastFrameNs;
            if (dt > 0L && dt < 2_000_000_000L) {
                FRAME_TIMES_NS[cursor] = dt;
                cursor = (cursor + 1) % SAMPLE_SIZE;
                if (count < SAMPLE_SIZE) count++;

                double ms = dt / 1_000_000.0;
                smoothedFrameMs = smoothedFrameMs * 0.8 + ms * 0.2;
                realTimeFps = smoothedFrameMs > 0.01 ? (int) Math.round(1000.0 / smoothedFrameMs) : 0;
                DynamicStabilizer.update(smoothedFrameMs);
            }
        }
        lastFrameNs = now;
        frameAccum++;

        if (lastPingUpdateNs == 0L || now - lastPingUpdateNs >= 500_000_000L) {
            updatePing();
            lastPingUpdateNs = now;
        }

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
            lastEntitiesOccluded = entitiesOccludedTick;
            lastEntitiesDrawn = entitiesDrawnTick;
            lastBeCulled = blockEntitiesCulledTick;
            lastBeOccluded = blockEntitiesOccludedTick;
            lastBeDrawn = blockEntitiesDrawnTick;
        }

        entitiesCulledTick = 0;
        entitiesOccludedTick = 0;
        entitiesDrawnTick = 0;
        blockEntitiesCulledTick = 0;
        blockEntitiesOccludedTick = 0;
        blockEntitiesDrawnTick = 0;
    }

    public static double smoothedFrameMs() {
        return smoothedFrameMs;
    }

    private static void updatePing() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.isLocalServer()) {
            pingMs = -1;
            return;
        }
        ClientPacketListener conn = mc.getConnection();
        if (conn == null) {
            pingMs = -1;
            return;
        }
        PlayerInfo info = conn.getPlayerInfo(mc.player.getUUID());
        pingMs = info != null ? Math.max(0, info.getLatency()) : -1;
    }

    public static void markEntityDrawn() {
        entitiesDrawnTick++;
    }

    public static void markEntityCulled() {
        entitiesCulledTick++;
    }

    public static void markEntityOccluded() {
        entitiesOccludedTick++;
    }

    public static void markBlockEntityDrawn() {
        blockEntitiesDrawnTick++;
    }

    public static void markBlockEntityCulled() {
        blockEntitiesCulledTick++;
    }

    public static void markBlockEntityOccluded() {
        blockEntitiesOccludedTick++;
    }
}
