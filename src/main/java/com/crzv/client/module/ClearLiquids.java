package com.crzv.client.module;

public class ClearLiquids extends Feature {
    public final Setting water = add(Setting.bool("Clear Water", true));
    public final Setting lava = add(Setting.bool("Clear Lava", true));

    public ClearLiquids() {
        super("Clear Liquids", "See clearly in water and lava");
    }

    public static boolean water() {
        ClearLiquids m = Modules.CLEAR_LIQUIDS;
        return m != null && m.enabled && m.water.getBool();
    }

    public static boolean lava() {
        ClearLiquids m = Modules.CLEAR_LIQUIDS;
        return m != null && m.enabled && m.lava.getBool();
    }
}
