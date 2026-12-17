package com.larscrafter14.larsmod;

import com.larscrafter14.larsmod.compat.OptionalClothConfigBridge;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(LarsModClientMod.MOD_ID)
public class LarsMod {
    public LarsMod(IEventBus modEventBus, ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.CLIENT, LarsModClientConfig.SPEC);
        modContainer.registerExtensionPoint(IConfigScreenFactory.class, OptionalClothConfigBridge::create );
    }
}
