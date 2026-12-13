package com.larscrafter14.larsmod.compat;

import com.larscrafter14.larsmod.LarsModClientMod;
import me.shedaniel.clothconfig2.gui.ClothConfigScreen;
import net.minecraft.client.gui.screens.Screen;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.NeoForge;

import java.lang.reflect.Method;

public final class OptionalClothConfigBridge {
	private static final String PROVIDER_CLASS =
		"com.larscrafter14.testmod.client.compat.ClothConfigScreenProvider";


	public static Screen create(final ModContainer mod, Screen parent) {
		if (ModList.get().isLoaded("cloth_config")){
			try {
				return ClothConfigScreenProvider.create(mod, parent);
			} catch (Exception e) {
				LarsModClientMod.LOGGER.info("Failed to load cloth config screen");
				return new MenuScreenProvider(mod, parent);
			}
		} else {
			LarsModClientMod.LOGGER.info(ModList.get().toString());
			return new MenuScreenProvider(mod, parent);
		}
	}
}