package dev.fuyuki.client.core;

/**
 * Fast sin/cos lookup table and atan2 approximation.
 * Keeps max error tiny while trimming trig cost on ARM/Pojav CPUs.
 */
public final class FastMath {
    private static final int SIZE = 1 << 16;
    private static final int MASK = SIZE - 1;
    private static final int COS_SHIFT = SIZE >> 2;
    private static final float RAD_TO_INDEX = SIZE / (float) (Math.PI * 2.0);
    private static final float[] SIN = new float[SIZE];

    private static final double HALF_PI = Math.PI * 0.5;
    private static final double PI = Math.PI;

    static {
        for (int i = 0; i < SIZE; i++) {
            SIN[i] = (float) Math.sin((i * Math.PI * 2.0) / SIZE);
        }
        SIN[0] = 0.0F;
        SIN[SIZE >> 2] = 1.0F;
        SIN[SIZE >> 1] = 0.0F;
        SIN[(SIZE * 3) >> 2] = -1.0F;
    }

    private FastMath() {}

    public static void warm() {}

    public static float sin(float radians) {
        return SIN[(int) (radians * RAD_TO_INDEX) & MASK];
    }

    public static float cos(float radians) {
        return SIN[((int) (radians * RAD_TO_INDEX) + COS_SHIFT) & MASK];
    }

    public static double atan2(double y, double x) {
        if (x == 0.0) {
            if (y > 0.0) return HALF_PI;
            if (y < 0.0) return -HALF_PI;
            return 0.0;
        }
        double ay = Math.abs(y);
        double ax = Math.abs(x);
        double a = Math.min(ax, ay) / Math.max(ax, ay);
        double s = a * a;
        double r = ((-0.0464964749 * s + 0.15931422) * s - 0.327622764) * s * a + a;
        if (ay > ax) r = HALF_PI - r;
        if (x < 0.0) r = PI - r;
        return y < 0.0 ? -r : r;
    }
}
