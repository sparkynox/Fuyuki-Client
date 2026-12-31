package dev.fuyuki.client.core;

/**
 * High-speed sin/cos lookup table (Riven/65536-step style).
 * Keeps max error below ~0.0001 while cutting trig latency on ARM/Pojav CPUs.
 */
public final class FastMath {
    private static final int SIZE = 1 << 16;
    private static final int MASK = SIZE - 1;
    private static final int COS_SHIFT = SIZE >> 2;
    private static final float RAD_TO_INDEX = SIZE / (float) (Math.PI * 2.0);
    private static final float[] SIN = new float[SIZE];

    static {
        for (int i = 0; i < SIZE; i++) {
            SIN[i] = (float) Math.sin((i * Math.PI * 2.0) / SIZE);
        }
        // Snap cardinals to exact values so block face normals & axis rotations stay crisp.
        SIN[0] = 0.0F;
        SIN[SIZE >> 2] = 1.0F;
        SIN[SIZE >> 1] = 0.0F;
        SIN[(SIZE * 3) >> 2] = -1.0F;
    }

    private FastMath() {}

    public static void warm() {
        // Trigger static table init during mod load instead of first render frame.
    }

    public static float sin(float radians) {
        return SIN[(int) (radians * RAD_TO_INDEX) & MASK];
    }

    public static float cos(float radians) {
        return SIN[((int) (radians * RAD_TO_INDEX) + COS_SHIFT) & MASK];
    }
}
