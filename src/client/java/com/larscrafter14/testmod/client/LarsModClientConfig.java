package com.larscrafter14.testmod.client;


import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.larscrafter14.testmod.client.compat.ClothConfigScreenProvider.Pair;

import net.fabricmc.loader.api.FabricLoader;

public class LarsModClientConfig {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH =
            FabricLoader.getInstance().getConfigDir().resolve("larsmod.json");

    public boolean selfEnabled = true;
    public List<String> selfGreetings = new ArrayList<>();

    public boolean otherEnabled = true;
    public ArrayList<Pair<String, ArrayList<String>>> otherGreetings = new ArrayList<>();

    public boolean keepHighlighted = false;
    public boolean showDirections = false;
    public boolean showIcon = true;
    public String trackPlayer;

    public static LarsModClientConfig load() {
        if (!Files.exists(CONFIG_PATH)) {
            LarsModClientConfig cfg = new LarsModClientConfig();
            cfg.save();
            return cfg;
        }

        try {
            LarsModClientConfig cfg = GSON.fromJson(
                    Files.readString(CONFIG_PATH),
                    LarsModClientConfig.class
            );
            return cfg != null ? cfg : new LarsModClientConfig();
        } catch (IOException e) {
            throw new RuntimeException("Failed to load LarsMod config", e);
        }
    }

    public void save() {
        try {
            Files.writeString(CONFIG_PATH, GSON.toJson(this));
        } catch (IOException e) {
            throw new RuntimeException("Failed to save LarsMod config", e);
        }
    }

    public LarsModClientConfig copy() {
        LarsModClientConfig c = new LarsModClientConfig();
        c.showIcon = this.showIcon;
        c.showDirections = this.showDirections;
        c.keepHighlighted = this.keepHighlighted;
        c.selfEnabled = this.selfEnabled;
        c.selfGreetings = new ArrayList<>(this.selfGreetings);
        c.otherEnabled = this.otherEnabled;
        c.otherGreetings = new ArrayList<>(this.otherGreetings);
        c.trackPlayer = this.trackPlayer;
        return c;
    }
}
