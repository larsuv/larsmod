package com.larscrafter14.testmod.client;

import java.util.List;
import java.util.Objects;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.resources.Identifier;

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

	@SuppressWarnings("null")
	public static void register() {
		HudElementRegistry.attachElementBefore(
			VanillaHudElements.CHAT,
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

		if (!LarsModClientMod.areIconsShown() || (!LarsModClientMod.isHighlightActive() && LarsModClientMod.CONFIG.trackPlayer.isEmpty())) {
			return;
		}


		int screenWidth = graphics.guiWidth();
		int screenHeight = graphics.guiHeight();
		List<GetDirections.ScreenResult> results = GetDirections.projectAllPlayersHud(screenWidth, screenHeight);

		int size = 9;
		for (GetDirections.ScreenResult screenResult : results) {
			if ((!Objects.equals(LarsModClientMod.CONFIG.trackPlayer, screenResult.PlayerName()) && !LarsModClientMod.isHighlightActive()) || screenResult.PlayerName().isBlank()){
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
