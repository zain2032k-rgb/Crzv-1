package com.crzv.client.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.List;

public abstract class Feature {
    public final String name;
    public final String description;
    public boolean enabled;
    public int key = -1;
    public boolean keyWasDown;
    public float anim;
    public final List<Setting> settings = new ArrayList<>();

    protected Feature(String name, String description) {
        this.name = name;
        this.description = description;
    }

    protected Setting add(Setting s) {
        settings.add(s);
        return s;
    }

    /** More than one option => the menu shows the three-line button. */
    public boolean hasOptions() { return settings.size() > 1; }

    public boolean hasPreview() { return false; }

    public void preview(DrawContext c, int x, int y, int w, int h) {}

    public void setEnabled(boolean e) {
        if (enabled == e) return;
        enabled = e;
        if (e) onEnable(); else onDisable();
    }

    public void toggle() { setEnabled(!enabled); }

    public void onEnable() {}
    public void onDisable() {}
    public void onTick(MinecraftClient mc) {}

    /** Called every tick for features with a keybind. Default: toggle on key press. */
    public void onKey(boolean down, boolean wasDown) {
        if (down && !wasDown) toggle();
    }
}
