package com.crzv.client.module;

public class ClearWeather extends Feature {
    public ClearWeather() {
        super("Clear Weather", "Hides rain and thunder (client-side)");
    }

    public static boolean active() {
        return Modules.CLEAR_WEATHER != null && Modules.CLEAR_WEATHER.enabled;
    }
}
