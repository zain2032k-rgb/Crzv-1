package com.crzv.client.module;

public class Fullbright extends Feature {
    public Fullbright() {
        super("Fullbright", "Maximum brightness everywhere");
    }

    public static boolean active() {
        return Modules.FULLBRIGHT != null && Modules.FULLBRIGHT.enabled;
    }
}
