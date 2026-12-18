package com.crzv.client.gui;

import com.crzv.client.util.Colors;
import com.crzv.client.util.Gfx;
import net.minecraft.client.gui.DrawContext;

/** Menu backdrop: a black hole with an accretion disc and orbiting planets. */
public final class Scene {
    private Scene() {}

    private static final float[] ORB = {3.0f, 4.0f, 5.2f, 6.4f, 7.7f};
    private static final float[] SPD = {0.55f, 0.40f, 0.29f, 0.21f, 0.15f};
    private static final float[] SZ = {0.26f, 0.38f, 0.32f, 0.48f, 0.30f};
    private static final float[] PH = {0.5f, 2.1f, 3.7f, 5.0f, 1.2f};
    private static final int[] COL = {0xE0A060, 0x5AA0E8, 0xC8553D, 0xD9C28A, 0x7BD6C4};
    private static final float TILT = -0.22f, FLAT = 0.30f;

    public static void draw(DrawContext c, int w, int h, float t) {
        c.fillGradient(0, 0, w, h, 0xC4040410, 0xD8000006);

        for (int i = 0; i < 110; i++) {
            float x = Colors.hash(i * 2) * w, y = Colors.hash(i * 2 + 1) * h;
            float tw = 0.5f + 0.5f * (float) Math.sin(t * (0.8f + Colors.hash(i * 5)) * 2f + i);
            int a = (int) (40 + 120 * tw);
            c.fill((int) x, (int) y, (int) x + 1, (int) y + 1, (a << 24) | 0xFFFFFF);
        }

        float cx = w / 2f, cy = h / 2f;
        float R = Math.min(w, h) * 0.10f;

        for (int k = 0; k < 7; k++) {
            float rr = R * (3.4f - 0.34f * k);
            int a = 6 + k * 4;
            int rgb = Colors.lerp(0x6A3DFF, 0xFF8A3D, k / 6f) & 0xFFFFFF;
            Gfx.circle(c, cx, cy, rr, (a << 24) | rgb);
        }

        disc(c, t, cx, cy, R, false);
        planets(c, t, cx, cy, R, false);

        Gfx.circle(c, cx, cy, R * 1.12f, 0xE0FFE2B0);
        Gfx.circle(c, cx, cy, R * 1.05f, 0xFFFFA64D);
        Gfx.circle(c, cx, cy, R, 0xFF000000);

        disc(c, t, cx, cy, R, true);
        planets(c, t, cx, cy, R, true);
    }

    private static void disc(DrawContext c, float t, float cx, float cy, float R, boolean front) {
        float cs = (float) Math.cos(TILT * 0.6f), sn = (float) Math.sin(TILT * 0.6f);
        for (int i = 0; i < 240; i++) {
            float rk = Colors.hash(i * 13 + 7);
            float rad = R * (1.35f + 1.45f * rk);
            float speed = 2.2f / (float) Math.pow(rad / R, 1.5f);
            float ang = Colors.hash(i * 3) * 6.2832f + t * speed;
            float s = (float) Math.sin(ang);
            if ((s >= 0) != front) continue;
            float ox = (float) Math.cos(ang) * rad, oy = s * rad * 0.26f;
            int px = Math.round(cx + ox * cs - oy * sn), py = Math.round(cy + ox * sn + oy * cs);
            float heat = 1f - rk;
            int g = (int) (120 + 135 * heat), b = (int) (40 + 160 * heat * heat), a = (int) (120 + 90 * heat);
            int size = rk < 0.5f ? 2 : 1;
            c.fill(px, py, px + size, py + size, (a << 24) | (255 << 16) | (g << 8) | b);
        }
    }

    private static float[] pos(int i, float t, float cx, float cy, float R, float off) {
        float ang = PH[i] + t * SPD[i] + off;
        float ox = (float) Math.cos(ang) * ORB[i] * R, oy = (float) Math.sin(ang) * ORB[i] * R * FLAT;
        float cs = (float) Math.cos(TILT), sn = (float) Math.sin(TILT);
        return new float[]{cx + ox * cs - oy * sn, cy + ox * sn + oy * cs, (float) Math.sin(ang)};
    }

    private static void planets(DrawContext c, float t, float cx, float cy, float R, boolean front) {
        for (int i = 0; i < ORB.length; i++) {
            float[] p = pos(i, t, cx, cy, R, 0f);
            if ((p[2] >= 0) != front) continue;
            float r = SZ[i] * R * (1f + 0.25f * p[2]) * 1.5f;
            int rgb = COL[i];
            for (int k = 8; k >= 1; k--) {
                float[] q = pos(i, t, cx, cy, R, -k * 0.045f);
                int a = (int) (70 * (1 - k / 9f));
                c.fill(Math.round(q[0]), Math.round(q[1]), Math.round(q[0]) + 1, Math.round(q[1]) + 1, (a << 24) | rgb);
            }
            planet(c, p[0], p[1], r, rgb, cx, cy, i == 3);
        }
    }

    private static int shade(int rgb, float k) {
        int r = (int) (((rgb >> 16) & 0xFF) * k), g = (int) (((rgb >> 8) & 0xFF) * k), b = (int) ((rgb & 0xFF) * k);
        return (r << 16) | (g << 8) | b;
    }

    private static void ring(DrawContext c, float x, float y, float r, int sign, int color) {
        for (float a = 0; a < Math.PI; a += 0.04f) {
            for (int k = 0; k < 2; k++) {
                float rx = r * (1.9f - 0.3f * k), ry = r * (0.5f - 0.08f * k);
                int px = Math.round(x + (float) Math.cos(a) * rx), py = Math.round(y + sign * (float) Math.sin(a) * ry);
                c.fill(px, py, px + 1, py + 1, color);
            }
        }
    }

    private static void planet(DrawContext c, float x, float y, float r, int rgb, float hx, float hy, boolean ring) {
        float dx = hx - x, dy = hy - y;
        float len = (float) Math.sqrt(dx * dx + dy * dy);
        if (len < 1e-3f) len = 1f;
        dx /= len; dy /= len;
        if (ring) ring(c, x, y, r, -1, 0xB0E8D6A8);
        Gfx.circle(c, x, y, r, 0xFF000000 | shade(rgb, 0.35f));
        Gfx.circle(c, x + dx * r * 0.22f, y + dy * r * 0.22f, r * 0.78f, 0xFF000000 | rgb);
        Gfx.circle(c, x + dx * r * 0.42f, y + dy * r * 0.42f, r * 0.38f, 0x44FFFFFF);
        if (ring) ring(c, x, y, r, 1, 0xD0F2E2B8);
    }
}
