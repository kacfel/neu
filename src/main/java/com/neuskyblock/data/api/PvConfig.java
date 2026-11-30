package com.neuskyblock.data.api;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class PvConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance()
            .getConfigDir()
            .resolve("neuskyblock.json");

    private static volatile ConfigData data = loadInternal();

    private PvConfig() {}

    public static String getApiKey() {
        String key = data.hypixelApiKey;
        return key == null ? "" : key.trim();
    }

    public static boolean hasApiKey() {
        return !getApiKey().isEmpty();
    }

    public static synchronized boolean setApiKey(String apiKey) {
        ConfigData updated = new ConfigData();
        updated.hypixelApiKey = apiKey == null ? "" : apiKey.trim();
        data = updated;
        return saveInternal(updated);
    }

    private static ConfigData loadInternal() {
        if (!Files.exists(CONFIG_PATH)) {
            ConfigData defaults = new ConfigData();
            saveInternal(defaults);
            return defaults;
        }
        try {
            String raw = Files.readString(CONFIG_PATH, StandardCharsets.UTF_8);
            ConfigData parsed = GSON.fromJson(raw, ConfigData.class);
            return parsed != null ? parsed : new ConfigData();
        } catch (Exception ignored) {
            return new ConfigData();
        }
    }

    private static boolean saveInternal(ConfigData cfg) {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            Files.writeString(CONFIG_PATH, GSON.toJson(cfg), StandardCharsets.UTF_8);
            return true;
        } catch (IOException ignored) {
            return false;
        }
    }

    private static final class ConfigData {
        String hypixelApiKey = "";
    }
}
