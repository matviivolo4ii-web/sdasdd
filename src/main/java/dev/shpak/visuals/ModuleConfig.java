package dev.shpak.visuals;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

/** Читає config/shpak-visuals.json — його записує Nexora Launcher перед кожним запуском. */
public final class ModuleConfig {
    public static boolean fullbright = true;
    public static boolean hudFps = true;
    public static boolean hudCoords = false;
    public static boolean zoom = true;

    private ModuleConfig() {}

    public static void load() {
        Path file = FabricLoader.getInstance().getConfigDir().resolve("shpak-visuals.json");
        if (!Files.isRegularFile(file)) return;           // без лаунчера діють значення за замовчуванням
        try {
            JsonObject json = new Gson().fromJson(Files.readString(file), JsonObject.class);
            fullbright = bool(json, "fullbright", fullbright);
            hudFps = bool(json, "hud_fps", hudFps);
            hudCoords = bool(json, "hud_coords", hudCoords);
            zoom = bool(json, "zoom", zoom);
        } catch (Exception e) {
            ShpakVisuals.LOGGER.warn("Не вдалося прочитати shpak-visuals.json, лишаю значення за замовчуванням", e);
        }
    }

    private static boolean bool(JsonObject json, String key, boolean fallback) {
        return json != null && json.has(key) ? json.get(key).getAsBoolean() : fallback;
    }
}
