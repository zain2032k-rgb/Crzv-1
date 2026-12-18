package com.crzv.client.module;

import java.util.ArrayList;
import java.util.List;

public final class Modules {
    private Modules() {}

    public static final List<Feature> ALL = new ArrayList<>();
    public static BlockOverlay BLOCK_OVERLAY;
    public static CustomSky CUSTOM_SKY;
    public static Fullbright FULLBRIGHT;
    public static ClearWeather CLEAR_WEATHER;
    public static ClearLiquids CLEAR_LIQUIDS;
    public static Freelook FREELOOK;
    public static Hud HUD;

    public static void init() {
        BLOCK_OVERLAY = reg(new BlockOverlay());
        CUSTOM_SKY = reg(new CustomSky());
        FULLBRIGHT = reg(new Fullbright());
        CLEAR_WEATHER = reg(new ClearWeather());
        CLEAR_LIQUIDS = reg(new ClearLiquids());
        FREELOOK = reg(new Freelook());
        HUD = reg(new Hud());
    }

    private static <T extends Feature> T reg(T f) {
        ALL.add(f);
        return f;
    }
}
