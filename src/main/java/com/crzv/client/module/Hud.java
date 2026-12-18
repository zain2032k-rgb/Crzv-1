package com.crzv.client.module;

import com.crzv.client.util.Colors;
import com.crzv.client.util.Gfx;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.List;

public class Hud extends Feature {
    public final Setting watermark = add(Setting.bool("Watermark", true));
    public final Setting list = add(Setting.bool("Module List", true));

    public Hud() {
        super("HUD", "Watermark and active module list");
        enabled = true;
    }

    public void render(DrawContext c, float delta) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!enabled || mc.options.hudHidden) return;
        TextRenderer tr = mc.textRenderer;
        float t = System.nanoTime() / 1.0e9f;
        int accent = Colors.accent(t);

        if (watermark.getBool()) {
            int w = tr.getWidth("crzv client") + 16;
            Gfx.glass(c, 6, 6, w, 16, 6, 1f, -1f);
            c.drawTextWithShadow(tr, "crzv", 14, 10, accent);
            c.drawTextWithShadow(tr, " client", 14 + tr.getWidth("crzv"), 10, 0xFFFFFFFF);
        }

        if (list.getBool()) {
            List<String> names = new ArrayList<>();
            for (Feature f : Modules.ALL) if (f.enabled && f != this) names.add(f.name);
            names.sort((a, b) -> tr.getWidth(b) - tr.getWidth(a));
            int sw = mc.getWindow().getScaledWidth();
            int y = 6;
            for (String n : names) {
                int w = tr.getWidth(n) + 12;
                int x = sw - w - 6;
                Gfx.glass(c, x, y, w, 13, 4, 1f, -1f);
                c.drawTextWithShadow(tr, n, x + 6, y + 3, accent);
                y += 15;
            }
        }
    }
}
