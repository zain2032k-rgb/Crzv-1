package com.crzv.client.util;

import com.crzv.client.module.Feature;
import com.crzv.client.module.Modules;
import com.crzv.client.module.Setting;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public final class Config {
    private Config() {}

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("crzv.json");
    }

    public static void load() {
        Path f = file();
        if (!Files.exists(f)) return;
        try (Reader r = Files.newBufferedReader(f)) {
            JsonObject root = JsonParser.parseReader(r).getAsJsonObject();
            for (Feature m : Modules.ALL) {
                if (!root.has(m.name)) continue;
                JsonObject o = root.getAsJsonObject(m.name);
                if (o.has("enabled")) m.setEnabled(o.get("enabled").getAsBoolean());
                if (o.has("key")) m.key = o.get("key").getAsInt();
                if (o.has("settings")) {
                    JsonObject so = o.getAsJsonObject("settings");
                    for (Setting s : m.settings) {
                        if (so.has(s.name)) {
                            s.setRaw(so.get(s.name).getAsDouble());
                            if (s.type == Setting.Type.BOOL) s.anim = s.getBool() ? 1f : 0f;
                        }
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("[crzv] failed to load config: " + e);
        }
    }

    public static void save() {
        JsonObject root = new JsonObject();
        for (Feature m : Modules.ALL) {
            JsonObject o = new JsonObject();
            o.addProperty("enabled", m.enabled);
            o.addProperty("key", m.key);
            JsonObject so = new JsonObject();
            for (Setting s : m.settings) so.addProperty(s.name, s.value);
            o.add("settings", so);
            root.add(m.name, o);
        }
        try (Writer w = Files.newBufferedWriter(file())) {
            new GsonBuilder().setPrettyPrinting().create().toJson(root, w);
        } catch (Exception e) {
            System.err.println("[crzv] failed to save config: " + e);
        }
    }
}
