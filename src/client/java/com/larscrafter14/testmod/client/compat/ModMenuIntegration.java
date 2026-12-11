package com.larscrafter14.testmod.client.compat;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import net.fabricmc.loader.api.FabricLoader;
import org.jspecify.annotations.NonNull;

public class ModMenuIntegration implements ModMenuApi {
	@Override
	public @NonNull ConfigScreenFactory<?> getModConfigScreenFactory() {
		if (!FabricLoader.getInstance().isModLoaded("cloth-config")) {
			return ModMenuScreenProvider::new;
		}

		return OptionalClothConfigBridge::create;
	}
}