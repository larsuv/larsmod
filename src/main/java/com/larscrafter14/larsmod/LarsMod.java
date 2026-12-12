package com.larscrafter14.larsmod;

import com.larscrafter14.larsmod.compat.ClothConfigScreenProvider;
import com.larscrafter14.larsmod.compat.OptionalClothConfigBridge;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;

@Mod(LarsModClientMod.MOD_ID)
public class LarsMod {
    public LarsMod(IEventBus modEventBus, ModContainer modContainer) {

        // Register ourselves for server and other game events we are interested in.
        // Note that this is necessary if and only if we want *this* class (ExampleMod) to respond directly to events.
        // Do not add this line if there are no @SubscribeEvent-annotated functions in this class, like onServerStarting() below.

        // Register our mod's ModLarsModClientConfigSpec so that FML can create and load the LarsModClientConfig file for us
        modContainer.registerConfig(ModConfig.Type.CLIENT, LarsModClientConfig.SPEC);
        modContainer.registerExtensionPoint(IConfigScreenFactory.class, ClothConfigScreenProvider::create );
    }
}
