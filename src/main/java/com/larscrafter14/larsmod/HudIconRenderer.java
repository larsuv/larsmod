package com.larscrafter14.larsmod;

import java.util.List;
import java.util.Objects;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterHudLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaHudLayers;

@EventBusSubscriber(modid = LarsModClientMod.MOD_ID, value = Dist.CLIENT)
public final class HudIconRenderer {
	private static final Identifier ICON = Identifier.fromNamespaceAndPath(
			LarsModClientMod.MOD_ID,
		"textures/gui/target.png"
	);

	private static final Identifier HUD_ELEMENT_ID = Identifier.fromNamespaceAndPath(
		LarsModClientMod.MOD_ID,
		"target_icons"
	);

	private HudIconRenderer() {
	}

	@SubscribeEvent
	public static void registerLayers(RegisterHudLayersEvent event) {
		event.registerBelow(
			VanillaHudLayers.CHAT,
			HUD_ELEMENT_ID,
			HudIconRenderer::render
		);
	}

	@SuppressWarnings({ "unused", "null" })
	private static void render(GuiGraphicsExtractor graphics) {
		Minecraft client = Minecraft.getInstance();
		if (client.player == null) {
			return;
		}

		if (!LarsModClientMod.areIconsShown() || (!LarsModClientMod.isHighlightActive() && LarsModClientConfig.trackPlayer.get().isEmpty())) {
			return;
		}


		int screenWidth = graphics.guiWidth();
		int screenHeight = graphics.guiHeight();
		List<GetDirections.ScreenResult> results = GetDirections.projectAllPlayersHud(screenWidth, screenHeight);

		int size = 9;
		for (GetDirections.ScreenResult screenResult : results) {
			if ((!Objects.equals(LarsModClientConfig.trackPlayer.get(), screenResult.PlayerName()) && !LarsModClientMod.isHighlightActive()) || screenResult.PlayerName().isBlank()){
				continue;
			}
			int x = Math.round(screenResult.x() - size / 2.0F);
			int y = Math.round(screenResult.y() - size / 2.0F);
			String PlayerName = screenResult.PlayerName();

			graphics.blit(
				GuiPipeline.TEXTURED,
				ICON,
				x,
				y,
				0.0F,
				0.0F,
				size,
				size,
				size,
				size
			);
			graphics.centeredText(
					client.font,
					PlayerName,
					x,
					y - screenHeight/25,
					0xFFF0F0F0);
		}
	}
}
