package com.clickswap;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ClickSwapConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("clickswap.json");

    private static ClickSwapConfig instance = new ClickSwapConfig();

    /** true = only swapped while the key is held. false = key toggles swapping on/off. */
    public boolean holdMode = false;
    /** Show "Clicks swapped: ON/OFF" on the action bar when toggling. */
    public boolean showMessage = true;

    public static ClickSwapConfig get() {
        return instance;
    }

    public static void load() {
        try {
            if (Files.exists(FILE)) {
                ClickSwapConfig loaded = GSON.fromJson(Files.readString(FILE), ClickSwapConfig.class);
                if (loaded != null) {
                    instance = loaded;
                }
            }
        } catch (Exception e) {
            System.err.println("[ClickSwap] Could not read config, using defaults: " + e);
        }
        save();
    }

    public static void save() {
        try {
            Files.writeString(FILE, GSON.toJson(instance));
        } catch (IOException e) {
            System.err.println("[ClickSwap] Could not save config: " + e);
        }
    }
}
