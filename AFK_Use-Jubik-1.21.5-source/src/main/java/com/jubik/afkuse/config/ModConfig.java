package com.jubik.afkuse.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class ModConfig {
    private static final Logger LOGGER = LoggerFactory.getLogger("AFK_Use-Jubik/Config");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final File CONFIG_FILE = FabricLoader.getInstance().getConfigDir().resolve("afk_use_jubik.json").toFile();

    private static ModConfig INSTANCE;

    // AFK Settings
    private boolean afkEnabled = false;
    private boolean afkJumpEnabled = true;
    private boolean afkTurnEnabled = true;
    private boolean disablePauseOnLostFocus = true;

    // Hitbox Settings
    private boolean forceShowHitboxes = false;
    private boolean customHitboxColor = true;
    private boolean rainbowHitbox = false;
    private float hitboxRed = 1.0f;
    private float hitboxGreen = 0.2f;
    private float hitboxBlue = 0.2f;
    private float hitboxAlpha = 1.0f;

    public static ModConfig getInstance() {
        if (INSTANCE == null) {
            INSTANCE = load();
        }
        return INSTANCE;
    }

    public static ModConfig load() {
        if (CONFIG_FILE.exists()) {
            try (FileReader reader = new FileReader(CONFIG_FILE)) {
                ModConfig config = GSON.fromJson(reader, ModConfig.class);
                if (config != null) {
                    LOGGER.info("Config loaded successfully.");
                    return config;
                }
            } catch (Exception e) {
                LOGGER.error("Failed to load config file, creating default.", e);
            }
        }
        ModConfig config = new ModConfig();
        config.save();
        return config;
    }

    public void save() {
        try {
            File parent = CONFIG_FILE.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }
            try (FileWriter writer = new FileWriter(CONFIG_FILE)) {
                GSON.toJson(this, writer);
            }
        } catch (IOException e) {
            LOGGER.error("Failed to save config file.", e);
        }
    }

    // Getters and Setters
    public boolean isAfkEnabled() {
        return afkEnabled;
    }

    public void setAfkEnabled(boolean afkEnabled) {
        this.afkEnabled = afkEnabled;
        save();
    }

    public boolean isAfkJumpEnabled() {
        return afkJumpEnabled;
    }

    public void setAfkJumpEnabled(boolean afkJumpEnabled) {
        this.afkJumpEnabled = afkJumpEnabled;
        save();
    }

    public boolean isAfkTurnEnabled() {
        return afkTurnEnabled;
    }

    public void setAfkTurnEnabled(boolean afkTurnEnabled) {
        this.afkTurnEnabled = afkTurnEnabled;
        save();
    }

    public boolean isDisablePauseOnLostFocus() {
        return disablePauseOnLostFocus;
    }

    public void setDisablePauseOnLostFocus(boolean disablePauseOnLostFocus) {
        this.disablePauseOnLostFocus = disablePauseOnLostFocus;
        save();
    }

    public boolean isForceShowHitboxes() {
        return forceShowHitboxes;
    }

    public void setForceShowHitboxes(boolean forceShowHitboxes) {
        this.forceShowHitboxes = forceShowHitboxes;
        save();
    }

    public boolean isCustomHitboxColor() {
        return customHitboxColor;
    }

    public void setCustomHitboxColor(boolean customHitboxColor) {
        this.customHitboxColor = customHitboxColor;
        save();
    }

    public boolean isRainbowHitbox() {
        return rainbowHitbox;
    }

    public void setRainbowHitbox(boolean rainbowHitbox) {
        this.rainbowHitbox = rainbowHitbox;
        save();
    }

    public float getHitboxRed() {
        return hitboxRed;
    }

    public void setHitboxRed(float hitboxRed) {
        this.hitboxRed = Math.clamp(hitboxRed, 0.0f, 1.0f);
        save();
    }

    public float getHitboxGreen() {
        return hitboxGreen;
    }

    public void setHitboxGreen(float hitboxGreen) {
        this.hitboxGreen = Math.clamp(hitboxGreen, 0.0f, 1.0f);
        save();
    }

    public float getHitboxBlue() {
        return hitboxBlue;
    }

    public void setHitboxBlue(float hitboxBlue) {
        this.hitboxBlue = Math.clamp(hitboxBlue, 0.0f, 1.0f);
        save();
    }

    public float getHitboxAlpha() {
        return hitboxAlpha;
    }

    public void setHitboxAlpha(float hitboxAlpha) {
        this.hitboxAlpha = Math.clamp(hitboxAlpha, 0.0f, 1.0f);
        save();
    }

    public void setColor(float r, float g, float b, float a) {
        this.hitboxRed = Math.clamp(r, 0.0f, 1.0f);
        this.hitboxGreen = Math.clamp(g, 0.0f, 1.0f);
        this.hitboxBlue = Math.clamp(b, 0.0f, 1.0f);
        this.hitboxAlpha = Math.clamp(a, 0.0f, 1.0f);
        save();
    }
}
