package dev.monovisuals;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public final class Config {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("monovisuals.json");

    public static void load() {
        if (!Files.exists(FILE)) return;
        try {
            JsonObject root = new Gson().fromJson(Files.readString(FILE), JsonObject.class);
            for (Module m : Module.values()) {
                JsonObject o = root.getAsJsonObject(m.id);
                if (o == null) continue;
                m.enabled = o.get("enabled").getAsBoolean();
                if (m.movable()) {
                    m.x = Math.max(0, o.get("x").getAsInt());
                    m.y = Math.max(0, o.get("y").getAsInt());
                }
            }
        } catch (Exception e) {
            MonoVisuals.LOGGER.warn("Config is broken, using defaults", e);
        }
    }

    public static void save() {
        JsonObject root = new JsonObject();
        for (Module m : Module.values()) {
            JsonObject o = new JsonObject();
            o.addProperty("enabled", m.enabled);
            o.addProperty("x", m.x);
            o.addProperty("y", m.y);
            root.add(m.id, o);
        }
        try {
            Files.writeString(FILE, new Gson().toJson(root));
        } catch (Exception e) {
            MonoVisuals.LOGGER.warn("Cannot save config", e);
        }
    }
}
