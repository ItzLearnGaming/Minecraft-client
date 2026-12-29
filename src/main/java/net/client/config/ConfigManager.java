package net.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;
import net.client.module.HUDModule;
import net.client.module.Module;
import net.client.module.ModuleManager;
import net.client.module.setting.Setting;
import net.minecraft.client.Minecraft;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Persists module states, keybinds, settings, and HUD X/Y positions to a local JSON file
 * using the bundled Gson 2.2.4 library.
 */
public final class ConfigManager {

    private static final Logger LOGGER = LogManager.getLogger("PvPClient-Config");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private final File configDir;
    private final File configFile;

    public ConfigManager(String clientFolderName) {
        this.configDir = new File(Minecraft.getMinecraft().mcDataDir, clientFolderName);
        this.configFile = new File(this.configDir, "config.json");
    }

    public void load(ModuleManager moduleManager) {
        if (!this.configFile.exists()) {
            return;
        }
        BufferedReader reader = null;
        try {
            reader = new BufferedReader(new InputStreamReader(
                    new FileInputStream(this.configFile), StandardCharsets.UTF_8));
            JsonElement parsed = new JsonParser().parse(reader);
            if (parsed == null || !parsed.isJsonObject()) {
                return;
            }
            JsonObject root = parsed.getAsJsonObject();
            if (!root.has("modules") || !root.get("modules").isJsonObject()) {
                return;
            }
            JsonObject modulesObj = root.getAsJsonObject("modules");
            List<Module> modules = moduleManager.getModules();
            for (int i = 0, size = modules.size(); i < size; i++) {
                Module module = modules.get(i);
                if (!modulesObj.has(module.getName())) {
                    continue;
                }
                JsonElement modElem = modulesObj.get(module.getName());
                if (!modElem.isJsonObject()) {
                    continue;
                }
                JsonObject modObj = modElem.getAsJsonObject();
                if (modObj.has("enabled") && modObj.get("enabled").isJsonPrimitive()) {
                    module.setToggled(modObj.get("enabled").getAsBoolean());
                }
                if (modObj.has("keybind") && modObj.get("keybind").isJsonPrimitive()) {
                    module.setKeyCode(modObj.get("keybind").getAsInt());
                }
                if (module instanceof HUDModule) {
                    HUDModule hud = (HUDModule) module;
                    int x = modObj.has("x") ? modObj.get("x").getAsInt() : hud.getDefaultX();
                    int y = modObj.has("y") ? modObj.get("y").getAsInt() : hud.getDefaultY();
                    hud.setPosition(x, y);
                }
                if (modObj.has("settings") && modObj.get("settings").isJsonObject()) {
                    JsonObject settingsObj = modObj.getAsJsonObject("settings");
                    List<Setting<?>> settings = module.getSettings();
                    for (int s = 0, sSize = settings.size(); s < sSize; s++) {
                        Setting<?> setting = settings.get(s);
                        if (settingsObj.has(setting.getName())) {
                            setting.fromJson(settingsObj.get(setting.getName()));
                        }
                    }
                }
            }
            LOGGER.info("Loaded config from {}", this.configFile.getAbsolutePath());
        } catch (Exception ex) {
            LOGGER.error("Failed to load config file {}", this.configFile.getAbsolutePath(), ex);
        } finally {
            if (reader != null) {
                try {
                    reader.close();
                } catch (IOException ignored) {
                }
            }
        }
    }

    public void save(ModuleManager moduleManager) {
        if (!this.configDir.exists() && !this.configDir.mkdirs()) {
            LOGGER.warn("Could not create config directory {}", this.configDir.getAbsolutePath());
            return;
        }
        JsonObject root = new JsonObject();
        JsonObject modulesObj = new JsonObject();

        List<Module> modules = moduleManager.getModules();
        for (int i = 0, size = modules.size(); i < size; i++) {
            Module module = modules.get(i);
            JsonObject modObj = new JsonObject();
            modObj.addProperty("enabled", Boolean.valueOf(module.isToggled()));
            modObj.addProperty("keybind", Integer.valueOf(module.getKeyCode()));
            if (module instanceof HUDModule) {
                HUDModule hud = (HUDModule) module;
                modObj.addProperty("x", Integer.valueOf(hud.getX()));
                modObj.addProperty("y", Integer.valueOf(hud.getY()));
            }
            if (module.hasSettings()) {
                JsonObject settingsObj = new JsonObject();
                List<Setting<?>> settings = module.getSettings();
                for (int s = 0, sSize = settings.size(); s < sSize; s++) {
                    Setting<?> setting = settings.get(s);
                    settingsObj.add(setting.getName(), setting.toJson());
                }
                modObj.add("settings", settingsObj);
            }
            modulesObj.add(module.getName(), modObj);
        }
        root.add("modules", modulesObj);

        BufferedWriter writer = null;
        try {
            writer = new BufferedWriter(new OutputStreamWriter(
                    new FileOutputStream(this.configFile), StandardCharsets.UTF_8));
            GSON.toJson(root, writer);
            writer.flush();
            LOGGER.info("Saved config to {}", this.configFile.getAbsolutePath());
        } catch (IOException ex) {
            LOGGER.error("Failed to save config file {}", this.configFile.getAbsolutePath(), ex);
        } finally {
            if (writer != null) {
                try {
                    writer.close();
                } catch (IOException ignored) {
                }
            }
        }
    }

    public File getConfigFile() {
        return this.configFile;
    }
}
