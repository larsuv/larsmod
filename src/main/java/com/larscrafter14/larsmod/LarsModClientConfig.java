package com.larscrafter14.larsmod;


import java.util.ArrayList;
import java.util.List;

import com.larscrafter14.larsmod.compat.ClothConfigScreenProvider.Pair;
import net.neoforged.neoforge.common.ModConfigSpec;

public class LarsModClientConfig {

    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();



    public static final ModConfigSpec.BooleanValue selfEnabled = BUILDER
            .define("selfEnabled", true);
    public static final ModConfigSpec.ConfigValue<List<String>> selfGreetings = BUILDER
            .define("selfGreetings", new ArrayList<>());

    public static final ModConfigSpec.BooleanValue otherEnabled = BUILDER
            .define("otherEnabled", true);
    // In your config class
    public static final ModConfigSpec.ConfigValue<List<? extends String>> otherGreetings = BUILDER
            .comment("Format: \"key:greeting1,greeting2,greeting3\"")
            .comment("Example: \"Steve:Hello,Hi there,Welcome\"")
            .defineListAllowEmpty("otherGreetings", ArrayList::new, () -> "example:hello,hi", o -> o instanceof String);

    // Helper that returns the type you actually want
    public static ArrayList<Pair<String, ArrayList<String>>> getOtherGreetingsParsed() {
        ArrayList<Pair<String, ArrayList<String>>> result = new ArrayList<>();
        for (String entry : otherGreetings.get()) {
            int colon = entry.indexOf(':');
            if (colon <= 0) continue; // skip invalid lines

            String key = entry.substring(0, colon).trim();
            String rest = entry.substring(colon + 1).trim();

            ArrayList<String> greetings = new ArrayList<>();
            if (!rest.isEmpty()) {
                for (String g : rest.split(",")) {
                    String trimmed = g.trim();
                    if (!trimmed.isEmpty()) greetings.add(trimmed);
                }
            }
            result.add(Pair.of(key, greetings));
        }
        return result;
    }

    // Optional: way to write back if you need to modify it at runtime
    public static void setOtherGreetingsParsed(List<Pair<String, ArrayList<String>>> data) {
        List<String> serialized = new ArrayList<>();
        for (Pair<String, ArrayList<String>> pair : data) {
            String key = pair.getD();
            String joined = String.join(",", pair.getL());
            serialized.add(key + ":" + joined);
        }
        otherGreetings.set(serialized);
        otherGreetings.save(); // or whatever save method you use
    }

    public static final ModConfigSpec.BooleanValue keepHighlighted = BUILDER
            .define("keepHighlighted", false);
    public static final ModConfigSpec.BooleanValue showDirections = BUILDER
            .define("showDirections", false);
    public static final ModConfigSpec.BooleanValue showIcon = BUILDER
            .define("showIcon", true);
    public static ModConfigSpec.ConfigValue<String> trackPlayer = BUILDER
            .define("trackPlayer", "");
    public static final ModConfigSpec.BooleanValue showSphere = BUILDER
            .define("showSphere", true);
    public static ModConfigSpec.ConfigValue<Integer> radius = BUILDER
            .define("radius", 96);
    public static ModConfigSpec.ConfigValue<Integer> x = BUILDER
            .define("x", 0);
    public static ModConfigSpec.ConfigValue<Integer> y = BUILDER
            .define("y", 64);
    public static ModConfigSpec.ConfigValue<Integer> z = BUILDER
            .define("z", 0);
    public static ModConfigSpec.ConfigValue<Integer> layer = BUILDER
            .define("layer", 64);
    public static final ModConfigSpec.BooleanValue oneLayer = BUILDER
            .define("oneLayer", false);

    static final ModConfigSpec SPEC = BUILDER.build();

}