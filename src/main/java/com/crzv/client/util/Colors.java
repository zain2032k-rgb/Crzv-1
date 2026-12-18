package com.crzv.client.util;

public final class Colors {
    private Colors() {}

    public static final float[][] AURORA = {{0.20f, 0.90f, 1.00f}, {0.55f, 0.40f, 1.00f}, {1.00f, 0.35f, 0.80f}, {0.30f, 1.00f, 0.70f}};
    public static final float[][] SUNSET = {{1.00f, 0.45f, 0.25f}, {1.00f, 0.25f, 0.55f}, {0.70f, 0.30f, 1.00f}, {1.00f, 0.80f, 0.30f}};
    public static final float[][] OCEAN = {{0.10f, 0.80f, 1.00f}, {0.20f, 0.40f, 1.00f}, {0.20f, 1.00f, 0.80f}};
    public static final float[][] NEON = {{0.40f, 1.00f, 0.30f}, {0.10f, 1.00f, 0.90f}, {1.00f, 0.20f, 0.80f}};
    public static final float[][] RAINBOW = {{1f, 0.2f, 0.2f}, {1f, 0.8f, 0.2f}, {0.3f, 1f, 0.3f}, {0.2f, 0.9f, 1f}, {0.3f, 0.4f, 1f}, {0.9f, 0.3f, 1f}};
    public static final String[] PALETTE_NAMES = {"Aurora", "Sunset", "Ocean", "Neon", "Rainbow"};
    public static final float[][][] PALETTES = {AURORA, SUNSET, OCEAN, NEON, RAINBOW};

    /** Smoothly cycles through a palette. t is in palette cycles. */
    public static float[] palette(float[][] p, float t) {
        float x = (((t % 1f) + 1f) % 1f) * p.length;
        int i = (int) Math.floor(x);
        float f = x - i;
        f = f * f * (3f - 2f * f);
        float[] a = p[i % p.length], b = p[(i + 1) % p.length];
        return new float[]{a[0] + (b[0] - a[0]) * f, a[1] + (b[1] - a[1]) * f, a[2] + (b[2] - a[2]) * f};
    }

    private static int c8(float v) {
        return Math.max(0, Math.min(255, Math.round(v * 255f)));
    }

    public static int argb(float r, float g, float b, float a) {
        return (c8(a) << 24) | (c8(r) << 16) | (c8(g) << 8) | c8(b);
    }

    public static int argb(float[] c, float a) {
        return argb(c[0], c[1], c[2], a);
    }

    public static int withAlpha(int color, float a) {
        return (c8(a) << 24) | (color & 0xFFFFFF);
    }

    public static int lerp(int a, int b, float t) {
        int r = 0;
        for (int s = 24; s >= 0; s -= 8) {
            int x = (a >>> s) & 0xFF, y = (b >>> s) & 0xFF;
            r |= (Math.round(x + (y - x) * t) & 0xFF) << s;
        }
        return r;
    }

    public static int accent(float t) {
        return argb(palette(AURORA, t * 0.06f), 1f);
    }

    public static float hash(int n) {
        float x = (float) Math.sin(n * 12.9898f) * 43758.5453f;
        return x - (float) Math.floor(x);
    }
}
