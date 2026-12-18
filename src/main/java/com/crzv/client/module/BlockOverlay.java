package com.crzv.client.module;

import com.crzv.client.util.Clock;
import com.crzv.client.util.Colors;
import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import org.joml.Matrix4f;

public class BlockOverlay extends Feature {
    public final Setting palette = add(Setting.mode("Palette", 0, Colors.PALETTE_NAMES));
    public final Setting style = add(Setting.mode("Style", 1, "Fill", "Glow"));
    public final Setting speed = add(Setting.number("Speed", 1.0, 0.2, 3.0, 0.05));
    public final Setting opacity = add(Setting.number("Opacity", 0.38, 0.10, 0.80, 0.02));
    public final Setting hideOutline = add(Setting.bool("Hide Vanilla Outline", false));

    private final Clock clock = new Clock();

    public BlockOverlay() {
        super("Block Overlay", "Breathing colour overlay on the targeted block");
    }

    public static boolean hidesOutline() {
        BlockOverlay m = Modules.BLOCK_OVERLAY;
        return m != null && m.enabled && m.hideOutline.getBool();
    }

    private float[] color(float t) {
        return Colors.palette(Colors.PALETTES[palette.getIndex()], t * 0.12f);
    }

    private float breath(float t) {
        return 0.5f + 0.5f * (float) Math.sin(t * 2.2f);
    }

    private float alpha(float br) {
        return (float) opacity.get() * (0.35f + 0.65f * br);
    }

    // ---------------------------------------------------------------- world
    public void render(WorldRenderContext ctx) {
        if (!enabled) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world == null || !(mc.crosshairTarget instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) return;
        BlockPos pos = hit.getBlockPos();
        BlockState state = mc.world.getBlockState(pos);
        if (state.isAir()) return;
        VoxelShape shape = state.getOutlineShape(mc.world, pos);
        if (shape.isEmpty()) return;

        float t = clock.tick((float) speed.get());
        float[] col = color(t);
        float br = breath(t);
        float a = alpha(br);
        float e = 0.002f + 0.004f * br;
        boolean glow = style.getIndex() == 1;

        Vec3d cam = ctx.camera().getPos();
        MatrixStack ms = ctx.matrixStack();
        ms.push();
        ms.translate(pos.getX() - cam.x, pos.getY() - cam.y, pos.getZ() - cam.z);
        Matrix4f m = ms.peek().getPositionMatrix();

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);

        BufferBuilder b = Tessellator.getInstance().getBuffer();
        b.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
        shape.forEachBox((x1, y1, z1, x2, y2, z2) -> {
            box(b, m, (float) x1, (float) y1, (float) z1, (float) x2, (float) y2, (float) z2, e, col, a);
            if (glow) {
                box(b, m, (float) x1, (float) y1, (float) z1, (float) x2, (float) y2, (float) z2,
                        e + 0.025f + 0.02f * br, col, a * 0.28f);
            }
        });
        BufferRenderer.drawWithGlobalProgram(b.end());

        RenderSystem.depthMask(true);
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
        ms.pop();
    }

    private static void box(BufferBuilder b, Matrix4f m, float x1, float y1, float z1, float x2, float y2, float z2,
                            float e, float[] c, float a) {
        x1 -= e; y1 -= e; z1 -= e;
        x2 += e; y2 += e; z2 += e;
        float r = c[0], g = c[1], bl = c[2];
        quad(b, m, x1, y2, z1, x2, y2, z1, x2, y2, z2, x1, y2, z2, r, g, bl, a);              // top
        quad(b, m, x1, y1, z1, x2, y1, z1, x2, y1, z2, x1, y1, z2, r * .7f, g * .7f, bl * .7f, a); // bottom
        quad(b, m, x1, y1, z1, x2, y1, z1, x2, y2, z1, x1, y2, z1, r * .85f, g * .85f, bl * .85f, a); // north
        quad(b, m, x1, y1, z2, x2, y1, z2, x2, y2, z2, x1, y2, z2, r * .85f, g * .85f, bl * .85f, a); // south
        quad(b, m, x1, y1, z1, x1, y1, z2, x1, y2, z2, x1, y2, z1, r * .78f, g * .78f, bl * .78f, a); // west
        quad(b, m, x2, y1, z1, x2, y1, z2, x2, y2, z2, x2, y2, z1, r * .78f, g * .78f, bl * .78f, a); // east
    }

    private static void quad(BufferBuilder b, Matrix4f m,
                             float ax, float ay, float az, float bx, float by, float bz,
                             float cx, float cy, float cz, float dx, float dy, float dz,
                             float r, float g, float bl, float a) {
        b.vertex(m, ax, ay, az).color(r, g, bl, a).next();
        b.vertex(m, bx, by, bz).color(r, g, bl, a).next();
        b.vertex(m, cx, cy, cz).color(r, g, bl, a).next();
        b.vertex(m, dx, dy, dz).color(r, g, bl, a).next();
    }

    // -------------------------------------------------------------- preview
    @Override
    public boolean hasPreview() { return true; }

    @Override
    public void preview(DrawContext c, int x, int y, int w, int h) {
        float t = clock.tick((float) speed.get());
        float[] col = color(t);
        float br = breath(t);
        float a = alpha(br);

        c.enableScissor(x, y, x + w, y + h);
        c.fillGradient(x, y, x + w, y + h, 0xFF1B2638, 0xFF0B0F18);
        int s = 40;
        int bx = x + w / 2 - s / 2, by = y + h / 2 - s / 2;
        c.fill(bx, by, bx + s, by + s, 0xFF7C8088);
        c.fill(bx, by, bx + s, by + 4, 0xFF5FA043);
        c.fill(bx, by + 4, bx + s, by + 6, 0xFF6B4A2E);
        for (int i = 0; i < 12; i++) {
            int px = bx + 2 + (int) (Colors.hash(i) * (s - 6));
            int py = by + 8 + (int) (Colors.hash(i + 40) * (s - 12));
            c.fill(px, py, px + 2, py + 2, 0xFF6A6E75);
        }
        if (style.getIndex() == 1) {
            for (int k = 4; k >= 1; k--) {
                int e = k * 3 + (int) (br * 2);
                c.fill(bx - e, by - e, bx + s + e, by + s + e, Colors.argb(col, a * 0.10f));
            }
        }
        int e = (int) (br * 1.5f);
        c.fill(bx - e, by - e, bx + s + e, by + s + e, Colors.argb(col, a));
        c.disableScissor();
    }
}
