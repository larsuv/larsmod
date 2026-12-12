package com.larscrafter14.larsmod;


import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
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
    public static final ModConfigSpec.ConfigValue<ArrayList<Pair<String, ArrayList<String>>>> otherGreetings = BUILDER
            .define("otherGreetings", new ArrayList<>());

    public static final ModConfigSpec.BooleanValue keepHighlighted = BUILDER
            .define("keepHighlighted", false);
    public static final ModConfigSpec.BooleanValue showDirections = BUILDER
            .define("showDirections", false);
    public static final ModConfigSpec.BooleanValue showIcon = BUILDER
            .define("showIcon", true);
    public static ModConfigSpec.ConfigValue<String> trackPlayer = BUILDER
            .define("trackPlayer", "");;

    static final ModConfigSpec SPEC = BUILDER.build();

}