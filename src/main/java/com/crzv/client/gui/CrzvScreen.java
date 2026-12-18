package com.crzv.client.gui;

import com.crzv.client.CrzvClient;
import com.crzv.client.module.Feature;
import com.crzv.client.module.Modules;
import com.crzv.client.module.Setting;
import com.crzv.client.util.Colors;
import com.crzv.client.util.Config;
import com.crzv.client.util.Gfx;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class CrzvScreen extends Screen {
    private static final int CARD_H = 36, GAP = 8;

    private Feature open, listening;
    private Setting dragging;
    private float scroll, target;
    private final long start = System.nanoTime();

    public CrzvScreen() {
        super(Text.literal("crzv client"));
    }

    // ------------------------------------------------------------- layout
    private int winW() { return Math.min(width - 24, 440); }
    private int winH() { return Math.min(height - 24, 292); }
    private int wx() { return (width - winW()) / 2; }
    private int wy() { return (height - winH()) / 2; }
    private int cx() { return wx() + 12; }
    private int cy() { return wy() + 36; }
    private int cw() { return winW() - 24; }
    private int ch() { return winH() - 36 - 12; }

    private static boolean in(double mx, double my, int[] r) { return mx >= r[0] && my >= r[1] && mx < r[0] + r[2] && my < r[1] + r[3]; }
    private static boolean in(double mx, double my, int x, int y, int w, int h) { return mx >= x && my >= y && mx < x + w && my < y + h; }

    private int cardW() { return (cw() - GAP) / 2; }
    private int[] card(int i) { return new int[]{cx() + (i % 2) * (cardW() + GAP), cy() + (i / 2) * (CARD_H + GAP) - Math.round(scroll), cardW(), CARD_H}; }
    private int[] toggleR(int[] k) { return new int[]{k[0] + k[2] - 34, k[1] + 6, 24, 12}; }
    private int[] burgerR(int[] k) { return new int[]{k[0] + k[2] - 54, k[1] + 6, 16, 12}; }
    private int[] chipR(int[] k) { return new int[]{k[0] + k[2] - 68, k[1] + 21, 60, 11}; }

    private int[] backR() { return new int[]{cx(), cy(), 46, 14}; }
    private int[] dToggleR() { return new int[]{cx() + cw() - 26, cy() + 1, 24, 12}; }
    private int[] dChipR() { return new int[]{cx() + cw() - 26 - 66, cy() + 1, 60, 12}; }
    private int[] previewR() { return new int[]{cx(), cy() + 20, cw(), 84}; }
    private int settingsTop() { return cy() + 112; }
    private int[] rowR(int i) { return new int[]{cx(), settingsTop() + i * 24 - Math.round(scroll), cw(), 20}; }
    private int[] ctrlR(int[] r) { return new int[]{r[0] + r[2] - 128, r[1] + 4, 120, 12}; }

    private float maxScroll() {
        if (open == null) {
            int rows = (Modules.ALL.size() + 1) / 2;
            return Math.max(0, rows * (CARD_H + GAP) - GAP - ch());
        }
        int total = open.settings.size() * 24 - 4;
        return Math.max(0, total - (cy() + ch() - settingsTop()));
    }

    private void openModule(Feature m) {
        open = m;
        scroll = target = 0;
        listening = null;
    }

    // ------------------------------------------------------------- render
    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        float t = (System.nanoTime() - start) / 1.0e9f;
        int accent = Colors.accent(t);

        Scene.draw(c, width, height, t);

        int wx = wx(), wy = wy(), ww = winW(), wh = winH();
        Gfx.glass(c, wx, wy, ww, wh, 12, 1f, t);

        MatrixStack ms = c.getMatrices();
        ms.push();
        ms.translate(wx + 14, wy + 9, 0);
        ms.scale(1.7f, 1.7f, 1f);
        c.drawTextWithShadow(textRenderer, "crzv", 0, 0, accent);
        ms.pop();
        c.drawTextWithShadow(textRenderer, "client", wx + 14 + (int) (textRenderer.getWidth("crzv") * 1.7f) + 4, wy + 16, 0xFFE8EEFF);
        String hint = CrzvClient.OPEN.getBoundKeyLocalizedText().getString() + " to close";
        c.drawTextWithShadow(textRenderer, hint, wx + ww - 14 - textRenderer.getWidth(hint), wy + 16, 0xFF8E9ABB);
        c.fill(wx + 12, wy + 30, wx + ww - 12, wy + 31, 0x30FFFFFF);

        target = Math.max(0, Math.min(maxScroll(), target));
        scroll += (target - scroll) * 0.35f;

        if (open == null) renderList(c, mx, my, accent);
        else renderDetail(c, mx, my, t, accent);
    }

    private void renderList(DrawContext c, int mx, int my, int accent) {
        c.enableScissor(cx(), cy(), cx() + cw(), cy() + ch());
        for (int i = 0; i < Modules.ALL.size(); i++) {
            Feature m = Modules.ALL.get(i);
            int[] k = card(i);
            if (k[1] + k[3] < cy() || k[1] > cy() + ch()) continue;
            boolean hov = in(mx, my, k) && in(mx, my, cx(), cy(), cw(), ch());
            m.anim += ((m.enabled ? 1f : 0f) - m.anim) * 0.25f;

            Gfx.glass(c, k[0], k[1], k[2], k[3], 8, hov ? 1.6f : 1f, -1f);
            if (m.anim > 0.02f) c.fill(k[0] + 3, k[1] + 9, k[0] + 5, k[1] + k[3] - 9, Colors.withAlpha(accent, m.anim));
            c.drawTextWithShadow(textRenderer, m.name, k[0] + 11, k[1] + 8, 0xFFFFFFFF);
            c.drawTextWithShadow(textRenderer, textRenderer.trimToWidth(m.description, k[2] - 11 - 74), k[0] + 11, k[1] + 21, 0xFF93A0C4);

            int[] tg = toggleR(k);
            pill(c, tg[0], tg[1], tg[2], tg[3], m.anim, accent);
            if (m.hasOptions()) {
                int[] bg = burgerR(k);
                burger(c, bg, in(mx, my, bg));
            }
            chip(c, chipR(k), keyText(m), in(mx, my, chipR(k)), listening == m);
        }
        c.disableScissor();
    }

    private void renderDetail(DrawContext c, int mx, int my, float t, int accent) {
        Feature m = open;

        int[] b = backR();
        Gfx.glass(c, b[0], b[1], b[2], b[3], 5, in(mx, my, b) ? 1.6f : 1f, -1f);
        c.drawCenteredTextWithShadow(textRenderer, "< Back", b[0] + b[2] / 2, b[1] + 3, 0xFFFFFFFF);
        c.drawTextWithShadow(textRenderer, m.name, b[0] + b[2] + 8, b[1] + 3, accent);

        m.anim += ((m.enabled ? 1f : 0f) - m.anim) * 0.25f;
        int[] tg = dToggleR();
        pill(c, tg[0], tg[1], tg[2], tg[3], m.anim, accent);
        int[] ck = dChipR();
        chip(c, ck, keyText(m), in(mx, my, ck), listening == m);

        int[] p = previewR();
        c.enableScissor(p[0] + 2, p[1] + 2, p[0] + p[2] - 2, p[1] + p[3] - 2);
        if (m.hasPreview()) {
            m.preview(c, p[0] + 2, p[1] + 2, p[2] - 4, p[3] - 4);
        } else {
            c.fill(p[0] + 2, p[1] + 2, p[0] + p[2] - 2, p[1] + p[3] - 2, 0x66000000);
            c.drawCenteredTextWithShadow(textRenderer, "No preview for this module", p[0] + p[2] / 2, p[1] + p[3] / 2 - 4, 0xFF8E9ABB);
        }
        c.disableScissor();
        Gfx.glass(c, p[0], p[1], p[2], p[3], 8, 0.5f, -1f);
        c.drawTextWithShadow(textRenderer, "PREVIEW", p[0] + 8, p[1] + 6, 0x99FFFFFF);

        c.enableScissor(cx(), settingsTop() - 2, cx() + cw(), cy() + ch());
        for (int i = 0; i < m.settings.size(); i++) {
            Setting s = m.settings.get(i);
            int[] row = rowR(i);
            if (row[1] + row[3] < settingsTop() - 2 || row[1] > cy() + ch()) continue;
            int[] ct = ctrlR(row);
            Gfx.glass(c, row[0], row[1], row[2], row[3], 6, in(mx, my, row) ? 1.4f : 0.9f, -1f);
            c.drawTextWithShadow(textRenderer, s.name, row[0] + 10, row[1] + 6, 0xFFFFFFFF);
            switch (s.type) {
                case BOOL -> {
                    s.anim += ((s.getBool() ? 1f : 0f) - s.anim) * 0.25f;
                    pill(c, ct[0] + ct[2] - 24, ct[1], 24, 12, s.anim, accent);
                }
                case NUMBER -> {
                    Gfx.roundRect(c, ct[0], ct[1], ct[2], ct[3], 6, 0x30FFFFFF);
                    int fw = Math.max(8, (int) (ct[2] * s.norm()));
                    Gfx.roundRect(c, ct[0], ct[1], fw, ct[3], 6, Colors.withAlpha(accent, 0.75f));
                    c.drawCenteredTextWithShadow(textRenderer, s.display(), ct[0] + ct[2] / 2, ct[1] + 2, 0xFFFFFFFF);
                }
                case MODE -> {
                    Gfx.glass(c, ct[0], ct[1] - 1, ct[2], ct[3] + 2, 6, in(mx, my, ct) ? 1.6f : 1f, -1f);
                    c.drawCenteredTextWithShadow(textRenderer, "< " + s.display() + " >", ct[0] + ct[2] / 2, ct[1] + 2, 0xFFFFFFFF);
                }
            }
        }
        c.disableScissor();
    }

    // ------------------------------------------------------------- widgets
    private String keyText(Feature m) {
        if (listening == m) return "...";
        if (m.key == -1) return "None";
        return textRenderer.trimToWidth(InputUtil.fromKeyCode(m.key, -1).getLocalizedText().getString(), 54);
    }

    private void pill(DrawContext c, int x, int y, int w, int h, float k, int accent) {
        int track = Colors.lerp(0x44FFFFFF, Colors.withAlpha(accent, 0.85f), k);
        Gfx.roundRect(c, x, y, w, h, h / 2, track);
        Gfx.circle(c, x + h / 2f + k * (w - h), y + h / 2f, h / 2f - 2, 0xFFFFFFFF);
    }

    private void chip(DrawContext c, int[] r, String text, boolean hover, boolean active) {
        Gfx.glass(c, r[0], r[1], r[2], r[3], 4, active ? 2f : (hover ? 1.6f : 1f), -1f);
        c.drawCenteredTextWithShadow(textRenderer, text, r[0] + r[2] / 2, r[1] + (r[3] - 8) / 2 + 1, active ? 0xFFFFE08A : 0xFFD6DEF5);
    }

    private void burger(DrawContext c, int[] r, boolean hover) {
        Gfx.glass(c, r[0], r[1], r[2], r[3], 4, hover ? 1.8f : 1f, -1f);
        for (int i = 0; i < 3; i++) c.fill(r[0] + 4, r[1] + 3 + i * 3, r[0] + r[2] - 4, r[1] + 4 + i * 3, 0xFFFFFFFF);
    }

    // ------------------------------------------------------------- input
    @Override
    public boolean mouseClicked(double mx, double my, int btn) {
        listening = null;
        if (open == null) {
            if (!in(mx, my, cx(), cy(), cw(), ch())) return super.mouseClicked(mx, my, btn);
            for (int i = 0; i < Modules.ALL.size(); i++) {
                int[] k = card(i);
                if (!in(mx, my, k)) continue;
                Feature m = Modules.ALL.get(i);
                if (btn == 0 && in(mx, my, toggleR(k))) { m.toggle(); return true; }
                if (btn == 0 && m.hasOptions() && in(mx, my, burgerR(k))) { openModule(m); return true; }
                if (in(mx, my, chipR(k))) {
                    if (btn == 0) listening = m;
                    else if (btn == 1) m.key = -1;
                    return true;
                }
                if (btn == 0) m.toggle();
                else if (btn == 1 && m.hasOptions()) openModule(m);
                return true;
            }
        } else {
            if (btn == 0 && in(mx, my, backR())) { open = null; scroll = target = 0; return true; }
            if (btn == 0 && in(mx, my, dToggleR())) { open.toggle(); return true; }
            if (in(mx, my, dChipR())) {
                if (btn == 0) listening = open;
                else if (btn == 1) open.key = -1;
                return true;
            }
            if (!in(mx, my, cx(), settingsTop() - 2, cw(), cy() + ch() - settingsTop() + 2)) return true;
            for (int i = 0; i < open.settings.size(); i++) {
                Setting s = open.settings.get(i);
                int[] row = rowR(i), ct = ctrlR(row);
                if (!in(mx, my, row)) continue;
                switch (s.type) {
                    case BOOL -> { if (btn == 0) s.toggle(); }
                    case MODE -> { if (btn == 0) s.cycle(true); else if (btn == 1) s.cycle(false); }
                    case NUMBER -> {
                        if (btn == 0 && in(mx, my, ct)) {
                            dragging = s;
                            s.setNorm((mx - ct[0]) / ct[2]);
                        }
                    }
                }
                return true;
            }
        }
        return super.mouseClicked(mx, my, btn);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int btn, double dx, double dy) {
        if (dragging != null && open != null) {
            int idx = open.settings.indexOf(dragging);
            if (idx >= 0) {
                int[] ct = ctrlR(rowR(idx));
                dragging.setNorm((mx - ct[0]) / ct[2]);
                return true;
            }
        }
        return super.mouseDragged(mx, my, btn, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int btn) {
        dragging = null;
        return super.mouseReleased(mx, my, btn);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double amount) {
        target = (float) Math.max(0, Math.min(maxScroll(), target - amount * 18));
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (listening != null) {
            if (key == GLFW.GLFW_KEY_ESCAPE) {
                // cancel
            } else if (key == GLFW.GLFW_KEY_BACKSPACE || key == GLFW.GLFW_KEY_DELETE) {
                listening.key = -1;
            } else {
                listening.key = key;
            }
            listening = null;
            return true;
        }
        if (CrzvClient.OPEN.matchesKey(key, scan)) {
            close();
            return true;
        }
        if (key == GLFW.GLFW_KEY_ESCAPE && open != null) {
            open = null;
            scroll = target = 0;
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }

    @Override
    public boolean shouldPause() { return false; }

    @Override
    public void removed() {
        Config.save();
    }
}
