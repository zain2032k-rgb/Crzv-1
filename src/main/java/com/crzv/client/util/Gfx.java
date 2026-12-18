package com.crzv.client.util;

import net.minecraft.client.gui.DrawContext;

public final class Gfx {
    private Gfx() {}

    public static void circle(DrawContext c, float cx, float cy, float r, int argb) {
        if (r < 0.5f) return;
        int icx = Math.round(cx), icy = Math.round(cy);
        int ir = (int) Math.ceil(r);
        for (int dy = -ir; dy <= ir; dy++) {
            float d = dy + 0.5f;
            float s = r * r - d * d;
            if (s <= 0) continue;
            int w = Math.round((float) Math.sqrt(s));
            if (w <= 0) continue;
            c.fill(icx - w, icy + dy, icx + w, icy + dy + 1, argb);
        }
    }

    /** Soft glowing blob built from stacked circles. */
    public static void soft(DrawContext c, float cx, float cy, float r, float[] rgb, float a) {
        int layers = 6;
        for (int k = 0; k < layers; k++) {
            float rr = r * (1f - k / (float) layers);
            circle(c, cx, cy, rr, Colors.argb(rgb, a / layers));
        }
    }

    private static int inset(int dy, int h, int r) {
        float d;
        if (dy < r) d = r - dy - 0.5f;
        else if (dy >= h - r) d = dy - (h - r) + 0.5f;
        else return 0;
        return r - Math.round((float) Math.sqrt(Math.max(0f, r * r - d * d)));
    }

    public static void roundRect(DrawContext c, int x, int y, int w, int h, int r, int argb) {
        r = Math.min(r, Math.min(w, h) / 2);
        for (int dy = 0; dy < h; dy++) {
            int in = inset(dy, h, r);
            c.fill(x + in, y + dy, x + w - in, y + dy + 1, argb);
        }
    }

    /**
     * Liquid-glass panel: translucent tinted body, bright rim, gloss strip and an
     * optional moving sheen (pass sheenT &lt; 0 to disable).
     */
    public static void glass(DrawContext c, int x, int y, int w, int h, int r, float strength, float sheenT) {
        r = Math.min(r, Math.min(w, h) / 2);
        for (int dy = 0; dy < h; dy++) {
            int in = inset(dy, h, r);
            float k = dy / (float) h;
            int a = Math.min(255, (int) ((0x40 * (1 - k) + 0x12 * k) * strength));
            c.fill(x + in, y + dy, x + w - in, y + dy + 1, (a << 24) | 0xD8E6FF);

            if (sheenT >= 0) {
                float span = w + 60;
                float bx = ((sheenT * 35f + dy * 0.8f) % span) - 30f;
                int x0 = (int) Math.max(x + in, x + bx);
                int x1 = (int) Math.min(x + w - in, x + bx + 16);
                if (x1 > x0) c.fill(x0, y + dy, x1, y + dy + 1, 0x14FFFFFF);
            }

            int ra = Math.min(255, (int) ((0x78 * (1 - k) + 0x28 * k) * Math.min(1.2f, strength)));
            int rim = (ra << 24) | 0xFFFFFF;
            if (dy == 0 || dy == h - 1) {
                c.fill(x + in, y + dy, x + w - in, y + dy + 1, rim);
            } else {
                int t = (dy < r || dy >= h - r) ? 2 : 1;
                c.fill(x + in, y + dy, x + in + t, y + dy + 1, rim);
                c.fill(x + w - in - t, y + dy, x + w - in, y + dy + 1, rim);
            }
        }
        if (w > r * 2 + 2 && h > 6) c.fill(x + r, y + 1, x + w - r, y + 3, 0x22FFFFFF);
    }
}
