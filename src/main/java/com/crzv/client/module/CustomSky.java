package com.crzv.client.module;

import com.crzv.client.util.Clock;
import com.crzv.client.util.Colors;
import com.crzv.client.util.Gfx;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;

public class CustomSky extends Feature {
    public static final String[] TYPES = {"Dark Lightning", "Sakura", "Space", "Nebula"};
    private static final float PERIOD = 7f;
    private static final float[][] NEB = {{0.90f, 0.20f, 0.70f}, {0.20f, 0.70f, 1.00f}, {0.50f, 0.25f, 1.00f}, {0.25f, 0.35f, 1.00f}};

    public final Setting sky = add(Setting.mode("Sky", 3, TYPES));
    public final Setting speed = add(Setting.number("Speed", 1.0, 0.2, 3.0, 0.05));
    public final Setting brightness = add(Setting.number("Brightness", 1.0, 0.3, 1.5, 0.05));
    public final Setting particles = add(Setting.bool("Particles", true));

    private final Clock clock = new Clock();

    public CustomSky() {
        super("Custom Sky", "Live animated skies");
    }

    public int type() { return sky.getIndex(); }
    public float bright() { return (float) brightness.get(); }
    public float time() { return clock.tick((float) speed.get()); }

    public static boolean shouldRender() {
        CustomSky s = Modules.CUSTOM_SKY;
        if (s == null || !s.enabled) return false;
        ClientWorld w = MinecraftClient.getInstance().world;
        return w != null && w.getRegistryKey() == World.OVERWORLD;
    }

    // ------------------------------------------------------- shared colours
    public static float flash(float t) {
        int n = (int) Math.floor(t / PERIOD);
        float local = t - n * PERIOD;
        float off = 0.5f + Colors.hash(n) * (PERIOD - 2.5f);
        float d = local - off;
        if (d < 0 || d > 1.4f) return 0f;
        float a = (float) Math.exp(-d * 8f);
        float b = d > 0.22f ? (float) Math.exp(-(d - 0.22f) * 6f) * 0.85f : 0f;
        return Math.min(1f, a + b);
    }

    public static int boltSeed(float t) { return (int) Math.floor(t / PERIOD); }

    public static float[] top(int type, float t) {
        switch (type) {
            case 0: { float f = flash(t); return new float[]{0.02f + 0.45f * f, 0.025f + 0.50f * f, 0.05f + 0.65f * f}; }
            case 1: { float p = 0.04f * (float) Math.sin(t * 0.3f); return new float[]{0.90f + p, 0.52f + p, 0.72f + p}; }
            case 2: return new float[]{0f, 0f, 0.012f};
            default: { float p = 0.5f + 0.5f * (float) Math.sin(t * 0.15f); return new float[]{0.03f + 0.05f * p, 0f, 0.10f + 0.06f * (1 - p)}; }
        }
    }

    public static float[] bottom(int type, float t) {
        switch (type) {
            case 0: { float f = flash(t); return new float[]{0.07f + 0.55f * f, 0.08f + 0.58f * f, 0.15f + 0.70f * f}; }
            case 1: { float p = 0.04f * (float) Math.sin(t * 0.3f); return new float[]{1.0f, 0.87f + p, 0.93f}; }
            case 2: return new float[]{0.015f, 0.03f, 0.09f};
            default: { float p = 0.5f + 0.5f * (float) Math.sin(t * 0.15f); return new float[]{0.12f + 0.08f * p, 0.04f, 0.25f + 0.10f * (1 - p)}; }
        }
    }

    // --------------------------------------------------------------- ticking
    @Override
    public void onTick(MinecraftClient mc) {
        if (!enabled || type() != 1 || !particles.getBool() || mc.player == null || !shouldRender()) return;
        ClientWorld w = mc.world;
        Random r = w.random;
        for (int i = 0; i < 3; i++) {
            double x = mc.player.getX() + (r.nextDouble() - 0.5) * 36;
            double y = mc.player.getY() + 3 + r.nextDouble() * 8;
            double z = mc.player.getZ() + (r.nextDouble() - 0.5) * 36;
            w.addParticle(ParticleTypes.CHERRY_LEAVES, x, y, z, 0, 0, 0);
        }
    }

    // --------------------------------------------------------------- preview
    @Override
    public boolean hasPreview() { return true; }

    @Override
    public void preview(DrawContext c, int x, int y, int w, int h) {
        float t = time();
        int type = type();
        float br = bright();
        float[] top = top(type, t), bot = bottom(type, t);
        float fl = type == 0 ? flash(t) : 0f;

        c.enableScissor(x, y, x + w, y + h);
        c.fillGradient(x, y, x + w, y + h,
                Colors.argb(top[0] * br, top[1] * br, top[2] * br, 1f),
                Colors.argb(bot[0] * br, bot[1] * br, bot[2] * br, 1f));

        // blobs: clouds / nebula / milky way
        int nb = type == 3 ? 6 : (type == 2 ? 3 : 5);
        for (int i = 0; i < nb; i++) {
            float cx = x + w * Colors.hash(i * 3 + 1) + (float) Math.sin(t * 0.1f + i) * 6f;
            float cy = y + h * 0.15f + h * 0.5f * Colors.hash(i * 3 + 2);
            float r = h * 0.5f * (0.5f + Colors.hash(i));
            float[] rgb;
            float a;
            switch (type) {
                case 0 -> { rgb = new float[]{0.06f + 0.5f * fl, 0.065f + 0.55f * fl, 0.09f + 0.75f * fl}; a = 0.55f; cy = y + h * 0.35f + h * 0.2f * Colors.hash(i * 3 + 2); }
                case 1 -> { rgb = new float[]{1f, 0.95f, 0.97f}; a = 0.35f; cy = y + h * 0.3f + h * 0.3f * Colors.hash(i * 3 + 2); }
                case 2 -> { rgb = new float[]{0.5f, 0.55f, 1f}; a = 0.10f; }
                default -> { rgb = NEB[i % 4]; a = 0.24f; }
            }
            Gfx.soft(c, cx, cy, r, new float[]{rgb[0] * br, rgb[1] * br, rgb[2] * br}, a);
        }

        // stars
        int[] stars = {40, 0, 110, 80};
        for (int i = 0; i < stars[type]; i++) {
            int sx = x + (int) (Colors.hash(i * 2) * w);
            int sy = y + (int) (Colors.hash(i * 2 + 1) * h * 0.85f);
            float tw = 0.5f + 0.5f * (float) Math.sin(t * (1.5f + Colors.hash(i + 9)) + i);
            c.fill(sx, sy, sx + 1, sy + 1, Colors.argb(1f, 1f, 1f, (0.25f + 0.75f * tw) * Math.min(1f, br)));
        }

        // sakura petals
        if (type == 1 && particles.getBool()) {
            for (int i = 0; i < 28; i++) {
                float px = x + (((Colors.hash(i) * w + t * (6 + 4 * Colors.hash(i + 9)) + (float) Math.sin(t * 1.3f + i) * 7f) % w) + w) % w;
                float py = y + ((Colors.hash(i + 50) * h + t * (14 + 8 * Colors.hash(i + 30))) % h);
                c.fill((int) px, (int) py, (int) px + 2, (int) py + 2, 0xFFFFD0E4);
                c.fill((int) px + 1, (int) py + 2, (int) px + 2, (int) py + 3, 0xFFFFB0CF);
            }
        }

        // lightning bolt
        if (type == 0 && fl > 0.02f) {
            int n = boltSeed(t);
            float bx = x + w * (0.2f + 0.6f * Colors.hash(n));
            int steps = 9;
            int segH = (int) (h * 0.72f / steps);
            int col = Colors.argb(0.85f, 0.9f, 1f, Math.min(1f, fl * 1.3f));
            int glow = Colors.argb(0.6f, 0.7f, 1f, fl * 0.35f);
            for (int i = 0; i < steps; i++) {
                float nx = bx + (Colors.hash(n * 131 + i) - 0.5f) * 14f;
                int y0 = y + i * segH, y1 = y0 + segH + 1;
                c.fill((int) Math.min(bx, nx) - 2, y0, (int) Math.max(bx, nx) + 3, y1, glow);
                c.fill((int) Math.min(bx, nx), y0, (int) Math.max(bx, nx) + 1, y1, col);
                bx = nx;
            }
        }

        // ground silhouette
        for (int px = 0; px < w; px++) {
            int hh = 7 + (int) (Math.sin(px * 0.07f) * 3 + Math.sin(px * 0.19f) * 2);
            c.fill(x + px, y + h - hh, x + px + 1, y + h, 0xFF090C09);
        }
        c.disableScissor();
    }
}
