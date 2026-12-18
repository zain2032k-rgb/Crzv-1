package com.crzv.client.render;

import com.crzv.client.module.CustomSky;
import com.crzv.client.module.Modules;
import com.crzv.client.util.Colors;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix4f;

import java.util.Random;

/** Draws the animated custom sky instead of the vanilla one. */
public final class SkyDome {
    private SkyDome() {}

    private static final float R = 100f;
    private static final int N_STARS = 900;
    private static final int N_BLOBS = 24;
    private static final int[] STAR_COUNT = {160, 0, 900, 520};
    private static final float[] RATE = {0.8f, 0.5f, 1.5f, 2.0f};
    private static final float[][] NEB = {{0.90f, 0.20f, 0.70f}, {0.20f, 0.70f, 1.00f}, {0.50f, 0.25f, 1.00f}, {0.25f, 0.35f, 1.00f}};

    private static final float[] SX = new float[N_STARS], SY = new float[N_STARS], SZ = new float[N_STARS];
    private static final float[] SS = new float[N_STARS], SP = new float[N_STARS];
    private static final float[] BX = new float[N_BLOBS], BY = new float[N_BLOBS], BZ = new float[N_BLOBS], BR = new float[N_BLOBS];
    private static final int[] BC = new int[N_BLOBS];
    private static final float[] CS = new float[15], SN = new float[15];
    private static final float[] BAS = new float[6];

    static {
        Random r = new Random(1337);
        for (int i = 0; i < N_STARS; i++) {
            float z = r.nextFloat() * 2 - 1;
            float a = r.nextFloat() * 6.2831853f;
            float rr = (float) Math.sqrt(1 - z * z);
            SX[i] = rr * (float) Math.cos(a);
            SY[i] = z;
            SZ[i] = rr * (float) Math.sin(a);
            SS[i] = 0.25f + r.nextFloat() * 0.6f;
            SP[i] = r.nextFloat() * 6.28f;
        }
        for (int i = 0; i < N_BLOBS; i++) {
            float z = r.nextFloat() * 2 - 1;
            float a = r.nextFloat() * 6.2831853f;
            float rr = (float) Math.sqrt(1 - z * z);
            BX[i] = rr * (float) Math.cos(a);
            BY[i] = z;
            BZ[i] = rr * (float) Math.sin(a);
            BR[i] = r.nextFloat();
            BC[i] = r.nextInt(4);
        }
        for (int i = 0; i <= 14; i++) {
            CS[i] = (float) Math.cos(i * 2 * Math.PI / 14);
            SN[i] = (float) Math.sin(i * 2 * Math.PI / 14);
        }
    }

    private static void v(BufferBuilder b, Matrix4f m, float x, float y, float z, float r, float g, float bl, float a) {
        b.vertex(m, x, y, z).color(r, g, bl, a).next();
    }

    private static void basis(float dx, float dy, float dz) {
        float rx = dz, rz = -dx;
        float rl = (float) Math.sqrt(rx * rx + rz * rz);
        if (rl < 1e-4f) { rx = 1; rz = 0; rl = 1; }
        rx /= rl; rz /= rl;
        BAS[0] = rx; BAS[1] = 0; BAS[2] = rz;
        BAS[3] = dy * rz;
        BAS[4] = dz * rx - dx * rz;
        BAS[5] = -dy * rx;
    }

    private static void dv(BufferBuilder b, Matrix4f m, float lat, float lon, float[] top, float[] bot, float br) {
        float cl = (float) Math.cos(lat);
        float x = cl * (float) Math.cos(lon) * R, y = (float) Math.sin(lat) * R, z = cl * (float) Math.sin(lon) * R;
        float k = (float) Math.pow(Math.max(0f, Math.sin(lat)), 0.6);
        float r = (bot[0] + (top[0] - bot[0]) * k) * br;
        float g = (bot[1] + (top[1] - bot[1]) * k) * br;
        float bl = (bot[2] + (top[2] - bot[2]) * k) * br;
        v(b, m, x, y, z, r, g, bl, 1f);
    }

    private static void blob(BufferBuilder b, Matrix4f m, float dx, float dy, float dz, float rad,
                             float r, float g, float bl, float ac, float ae) {
        float len = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        dx /= len; dy /= len; dz /= len;
        basis(dx, dy, dz);
        float rx = BAS[0], ry = BAS[1], rz = BAS[2], ux = BAS[3], uy = BAS[4], uz = BAS[5];
        float cx = dx * R, cy = dy * R, cz = dz * R;
        for (int i = 0; i < 14; i++) {
            float c0 = CS[i] * rad, s0 = SN[i] * rad, c1 = CS[i + 1] * rad, s1 = SN[i + 1] * rad;
            v(b, m, cx, cy, cz, r, g, bl, ac);
            v(b, m, cx + rx * c0 + ux * s0, cy + ry * c0 + uy * s0, cz + rz * c0 + uz * s0, r, g, bl, ae);
            v(b, m, cx + rx * c1 + ux * s1, cy + ry * c1 + uy * s1, cz + rz * c1 + uz * s1, r, g, bl, ae);
            v(b, m, cx, cy, cz, r, g, bl, ac);
        }
    }

    private static void star(BufferBuilder b, Matrix4f m, float dx, float dy, float dz, float s,
                             float r, float g, float bl, float a) {
        basis(dx, dy, dz);
        float rx = BAS[0] * s, ry = BAS[1] * s, rz = BAS[2] * s, ux = BAS[3] * s, uy = BAS[4] * s, uz = BAS[5] * s;
        float cx = dx * R, cy = dy * R, cz = dz * R;
        v(b, m, cx - rx - ux, cy - ry - uy, cz - rz - uz, r, g, bl, a);
        v(b, m, cx + rx - ux, cy + ry - uy, cz + rz - uz, r, g, bl, a);
        v(b, m, cx + rx + ux, cy + ry + uy, cz + rz + uz, r, g, bl, a);
        v(b, m, cx - rx + ux, cy - ry + uy, cz - rz + uz, r, g, bl, a);
    }

    private static void bolt(BufferBuilder b, Matrix4f m, int seed, float intensity) {
        float az = Colors.hash(seed * 7 + 1) * 6.2832f;
        float e0 = 0.9f + 0.3f * Colors.hash(seed * 5 + 3), e1 = 0.08f;
        int n = 16;
        float[] px = new float[n + 1], py = new float[n + 1], pz = new float[n + 1];
        for (int i = 0; i <= n; i++) {
            float k = i / (float) n;
            float e = e0 + (e1 - e0) * k;
            float a = az + (i == 0 ? 0f : (Colors.hash(seed * 131 + i) - 0.5f) * 0.10f);
            px[i] = (float) Math.cos(e) * (float) Math.cos(a) * 95f;
            py[i] = (float) Math.sin(e) * 95f;
            pz[i] = (float) Math.cos(e) * (float) Math.sin(a) * 95f;
        }
        float tx = -(float) Math.sin(az), tz = (float) Math.cos(az);
        for (int pass = 0; pass < 2; pass++) {
            float w = pass == 0 ? 3.6f : 0.9f;
            float a = pass == 0 ? 0.18f * intensity : Math.min(1f, intensity);
            for (int i = 0; i < n; i++) {
                v(b, m, px[i] - tx * w, py[i], pz[i] - tz * w, 0.75f, 0.82f, 1f, a);
                v(b, m, px[i] + tx * w, py[i], pz[i] + tz * w, 0.75f, 0.82f, 1f, a);
                v(b, m, px[i + 1] + tx * w, py[i + 1], pz[i + 1] + tz * w, 0.75f, 0.82f, 1f, a);
                v(b, m, px[i + 1] - tx * w, py[i + 1], pz[i + 1] - tz * w, 0.75f, 0.82f, 1f, a);
            }
        }
    }

    public static void render(MatrixStack ms) {
        CustomSky s = Modules.CUSTOM_SKY;
        float t = s.time();
        int type = s.type();
        float br = s.bright();
        float[] top = CustomSky.top(type, t), bot = CustomSky.bottom(type, t);
        float fl = type == 0 ? CustomSky.flash(t) : 0f;

        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        BufferBuilder b = Tessellator.getInstance().getBuffer();
        Matrix4f m0 = ms.peek().getPositionMatrix();

        // 1) gradient dome
        b.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
        int rings = 16, segs = 32;
        for (int i = 0; i < rings; i++) {
            float la0 = (float) (-Math.PI / 2 + Math.PI * i / rings);
            float la1 = (float) (-Math.PI / 2 + Math.PI * (i + 1) / rings);
            for (int j = 0; j < segs; j++) {
                float lo0 = (float) (2 * Math.PI * j / segs), lo1 = (float) (2 * Math.PI * (j + 1) / segs);
                dv(b, m0, la0, lo0, top, bot, br);
                dv(b, m0, la0, lo1, top, bot, br);
                dv(b, m0, la1, lo1, top, bot, br);
                dv(b, m0, la1, lo0, top, bot, br);
            }
        }
        BufferRenderer.drawWithGlobalProgram(b.end());

        ms.push();
        ms.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(t * RATE[type]));
        if (type >= 2) ms.multiply(RotationAxis.POSITIVE_X.rotationDegrees(25f));
        Matrix4f m1 = ms.peek().getPositionMatrix();

        // 2) normal-blend layer: clouds / planet
        if (type != 3) {
            b.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
            if (type == 0) {
                float k = Math.min(1f, fl * 1.2f);
                float cr = 0.05f + 0.55f * k, cg = 0.055f + 0.60f * k, cb = 0.08f + 0.80f * k;
                for (int i = 0; i < 14; i++) {
                    blob(b, m1, BX[i], 0.06f + 0.45f * Math.abs(BY[i]), BZ[i], 38f + BR[i] * 30f,
                            cr * br, cg * br, cb * br, 0.65f, 0f);
                }
            } else if (type == 1) {
                for (int i = 0; i < 10; i++) {
                    blob(b, m1, BX[i], 0.06f + 0.45f * Math.abs(BY[i]), BZ[i], 34f + BR[i] * 28f,
                            br, 0.95f * br, 0.97f * br, 0.50f, 0f);
                }
            } else {
                blob(b, m1, 0.5f, 0.30f, -0.8f, 9f, 0.50f * br, 0.28f * br, 0.20f * br, 1f, 1f);
                blob(b, m1, 0.53f, 0.33f, -0.8f, 6.2f, 0.85f * br, 0.55f * br, 0.35f * br, 1f, 1f);
            }
            BufferRenderer.drawWithGlobalProgram(b.end());
        }

        // 3) additive layer: stars, nebula, glow, lightning
        RenderSystem.blendFunc(GlStateManager.SrcFactor.SRC_ALPHA, GlStateManager.DstFactor.ONE);
        b.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
        for (int i = 0; i < STAR_COUNT[type]; i++) {
            float tw = 0.55f + 0.45f * (float) Math.sin(t * (1.2f + SP[i] * 0.4f) + SP[i] * 10f);
            boolean warm = SP[i] > 3.2f;
            star(b, m1, SX[i], SY[i], SZ[i], SS[i] * (type == 2 ? 1.1f : 1f),
                    warm ? 1f : 0.85f, warm ? 0.92f : 0.9f, warm ? 0.8f : 1f, tw * Math.min(1f, br));
        }
        if (type == 1) {
            blob(b, m1, 0.3f, 0.45f, 0.85f, 45f, br, 0.85f * br, 0.7f * br, 0.55f, 0f);
        } else if (type == 2) {
            for (int i = 0; i < 12; i++) {
                float a = (float) (i * 2 * Math.PI / 12);
                float tilt = 0.9f;
                float dx = (float) Math.cos(a) + (BX[i] * 0.15f);
                float dy = -(float) Math.sin(a) * (float) Math.sin(tilt) + BY[i] * 0.12f;
                float dz = (float) Math.sin(a) * (float) Math.cos(tilt) + BZ[i] * 0.15f;
                blob(b, m1, dx, dy, dz, 30f + BR[i] * 14f, 0.55f * br, 0.6f * br, br, 0.13f, 0f);
            }
            blob(b, m1, 0.5f, 0.30f, -0.8f, 18f, 0.9f * br, 0.5f * br, 0.3f * br, 0.25f, 0f);
        } else if (type == 3) {
            for (int i = 0; i < 16; i++) {
                float[] c = NEB[BC[i]];
                blob(b, m1, BX[i], BY[i], BZ[i], 28f + BR[i] * 40f, c[0] * br, c[1] * br, c[2] * br, 0.30f, 0f);
            }
        }
        if (type == 0 && fl > 0.02f) bolt(b, m0, CustomSky.boltSeed(t), fl * br);
        BufferRenderer.drawWithGlobalProgram(b.end());
        ms.pop();

        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
        RenderSystem.enableCull();
    }
}
