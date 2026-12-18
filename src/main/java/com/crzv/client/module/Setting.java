package com.crzv.client.module;

import java.util.Locale;

public class Setting {
    public enum Type { BOOL, NUMBER, MODE }

    public final String name;
    public final Type type;
    public double value, min, max, step;
    public String[] modes;
    public float anim;

    private Setting(String name, Type type) {
        this.name = name;
        this.type = type;
    }

    public static Setting bool(String name, boolean def) {
        Setting s = new Setting(name, Type.BOOL);
        s.value = def ? 1 : 0;
        s.anim = def ? 1f : 0f;
        return s;
    }

    public static Setting number(String name, double def, double min, double max, double step) {
        Setting s = new Setting(name, Type.NUMBER);
        s.value = def;
        s.min = min;
        s.max = max;
        s.step = step;
        return s;
    }

    public static Setting mode(String name, int def, String... modes) {
        Setting s = new Setting(name, Type.MODE);
        s.value = def;
        s.modes = modes;
        return s;
    }

    public boolean getBool() { return value > 0.5; }
    public int getIndex() { return (int) Math.round(value); }
    public double get() { return value; }
    public void toggle() { value = getBool() ? 0 : 1; }

    public void cycle(boolean forward) {
        int n = modes.length;
        value = (getIndex() + (forward ? 1 : -1) + n) % n;
    }

    public double norm() { return (value - min) / (max - min); }

    public void setNorm(double t) {
        t = Math.max(0, Math.min(1, t));
        double v = min + (max - min) * t;
        if (step > 0) v = Math.round(v / step) * step;
        value = Math.max(min, Math.min(max, v));
    }

    public void setRaw(double v) {
        switch (type) {
            case BOOL -> value = v > 0.5 ? 1 : 0;
            case MODE -> value = Math.max(0, Math.min(modes.length - 1, Math.round(v)));
            default -> value = Math.max(min, Math.min(max, v));
        }
    }

    public String display() {
        return switch (type) {
            case BOOL -> getBool() ? "On" : "Off";
            case MODE -> modes[getIndex()];
            default -> String.format(Locale.ROOT, "%.2f", value);
        };
    }
}
