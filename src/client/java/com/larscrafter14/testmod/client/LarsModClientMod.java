package com.larscrafter14.testmod.client;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;

import com.larscrafter14.testmod.client.SuggestionProviders.ListedProvider;
import com.larscrafter14.testmod.client.SuggestionProviders.PlayerSuggestionProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.larscrafter14.testmod.client.compat.ClothConfigScreenProvider.Pair;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.literal;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class LarsModClientMod implements ClientModInitializer {
	public static final String MOD_ID = "larsmod";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static long joinWorldAt = 0L;
	public static LarsModClientConfig CONFIG = LarsModClientConfigHolder.get();


	private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
			Identifier.fromNamespaceAndPath(MOD_ID, "general")
	);

	public static KeyMapping TOGGLE_KEY;
	public static KeyMapping HOLD_KEY;
	public static KeyMapping DIR_KEY;
	public static KeyMapping ICON_KEY;
	
	public static boolean areIconsShown() {
		if (CONFIG == null) {
			return false;
		}

		return CONFIG.showIcon;
	}
	public static boolean isHighlightActive() {
		if (CONFIG == null) {
			return false;
		}

		if (CONFIG.keepHighlighted) {
			return true;
		}

		return HOLD_KEY != null && HOLD_KEY.isDown();
	}

	public static boolean areDirectionsShown(){
		if (CONFIG == null){
			return false;
		}
        return CONFIG.showDirections;
    }
	private static void sendList(
		FabricClientCommandSource src,
		List<String> list
	) {
		if (list.isEmpty()) {
			src.sendFeedback(Component.literal("Auto greeting" + ": <empty>"));
			return;
		}

		src.sendFeedback(Component.literal("Auto greeting" + ":"));

		int i = 1;
		for (String s : list) {
			src.sendFeedback(Component.literal(i++ + ". " + s));
		}
	}
	private static void sendPair(
		FabricClientCommandSource src,
		ArrayList<Pair<String, ArrayList<String>>> pair
	){
		if (pair.isEmpty()) {
			src.sendFeedback(Component.literal("Auto greeting" + ": <empty>"));
			return;
		}

		src.sendFeedback(Component.literal("Auto greeting" + ":"));

		AtomicInteger i = new AtomicInteger(1);
		for (Pair<String, ArrayList<String>> p : pair){
			src.sendFeedback(Component.literal(p.getD()));
			for (String s : p.getL()){ 
				src.sendFeedback(Component.literal(i.getAndIncrement() + ". " + s));
			}
		}
	}

	@SuppressWarnings("null")
	private static LiteralArgumentBuilder<FabricClientCommandSource> buildStringListNode(
	) {
		@SuppressWarnings("null")
		RequiredArgumentBuilder<FabricClientCommandSource, String> addArg = argument("message", StringArgumentType.string());
		addArg = addArg.executes(ctx -> {
			String msg = StringArgumentType.getString(ctx, "message");
			if (CONFIG.selfGreetings.contains(msg)) {
				ctx.getSource().sendFeedback(Component.literal("Auto greeting" + ": \"" + msg + "\" already exists."));
				return 1;
			}
			CONFIG.selfGreetings.add(msg);
			CONFIG.save();
			ctx.getSource().sendFeedback(Component.literal("Auto greeting" + ": appended \"" + msg + "\"."));
			return 1;
		});
		
		

		return literal("message")
			.then(literal("add").then(addArg))

			.then(literal("remove")
				.executes(ctx -> {
					if (CONFIG.selfGreetings.isEmpty()) {
						ctx.getSource().sendFeedback(Component.literal("Auto greeting" + " is empty."));
						return 1;
					}
					CONFIG.selfGreetings.removeLast();
					CONFIG.save();
					ctx.getSource().sendFeedback(Component.literal("Auto greeting" + ": removed last item."));
					return 1;
				})


				.then(literal("@all")
					.executes(ctx -> {
						if (CONFIG.selfGreetings.isEmpty()) {
							ctx.getSource().sendFeedback(Component.literal("Auto greeting" + " is already empty."));
							return 1;
						}
						CONFIG.selfGreetings.clear();
						CONFIG.save();
						ctx.getSource().sendFeedback(Component.literal("Auto greeting" + ": all entries cleared."));
						return 1;
					})
				)
			)

			.then(literal("list")
				.executes(ctx -> {
					sendList(ctx.getSource(), CONFIG.selfGreetings);
					return 1;
				})
			);
	}

	private static LiteralArgumentBuilder<FabricClientCommandSource> buildStringPairNode(
	) {

		return literal("message")
			.then(literal("add").then(argument("player", StringArgumentType.word()).suggests(new PlayerSuggestionProvider(List.of("all"))).then(argument("message", StringArgumentType.string()).executes(ctx -> {
				String msg = StringArgumentType.getString(ctx, "message");
				String playerName = StringArgumentType.getString(ctx, "player");
				if (CONFIG.otherGreetings.stream().anyMatch(p -> p.getD().contains(playerName))) {
					if (CONFIG.otherGreetings.stream().anyMatch(p -> p.getL().contains(msg))){
						ctx.getSource().sendFeedback(Component.literal("Auto greeting" + ": \"" + msg + "\" already exists for \"" + playerName + "\"."));
						return 1;
					}
					for (Pair<String, ArrayList<String>> p : CONFIG.otherGreetings) {
						if (p.getD().contains(playerName)){
							p.getL().add(msg);
							CONFIG.save();
							ctx.getSource().sendFeedback(Component.literal("Auto greeting" + ": appended \"" + msg + "\" to \"" + playerName + "\"."));
							return 1;
						}
					}
				}
				CONFIG.otherGreetings.add(new Pair<>(playerName, new ArrayList<>(Collections.singletonList(msg))));
				CONFIG.save();
				ctx.getSource().sendFeedback(Component.literal("Auto greeting" + ": appended \"" + msg + "\" to \"" + playerName + "\"."));
				return 1;
			}).then(argument("index", IntegerArgumentType.integer()).executes(ctx -> {
						String msg = StringArgumentType.getString(ctx, "message");
						String playerName = StringArgumentType.getString(ctx, "player");
						int index = IntegerArgumentType.getInteger(ctx, "index");
						if (CONFIG.otherGreetings.stream().anyMatch(p -> p.getD().contains(playerName))) {
							if (CONFIG.otherGreetings.stream().anyMatch(p -> p.getL().contains(msg))){
								ctx.getSource().sendFeedback(Component.literal("Auto greeting" + ": \"" + msg + "\" already exists for \"" + playerName + "\"."));
								return 1;
							}
							for (Pair<String, ArrayList<String>> p : CONFIG.otherGreetings) {
								if (p.getD().contains(playerName)){
									p.getL().add(index, msg);
									CONFIG.save();
									ctx.getSource().sendFeedback(Component.literal("Auto greeting: appended \"" + msg + "\" to \"" + playerName + "\" at index " + index + "."));
									return 1;
								}
							}
						}
						CONFIG.otherGreetings.add(index, new Pair<>(playerName, new ArrayList<>(Collections.singletonList(msg))));
						CONFIG.save();
						ctx.getSource().sendFeedback(Component.literal("Auto greeting" + ": appended \"" + msg + "\" to \"" + playerName + "\" at index " + index + "."));
						return 1;
					})))))

			.then(literal("remove")
					.then(argument("player", StringArgumentType.word()).suggests(new ListedProvider()).executes(ctx->{
						for (Pair<String, ArrayList<String>> p : CONFIG.otherGreetings) {
							if (p.getD().contains(StringArgumentType.getString(ctx, "player"))){
								CONFIG.otherGreetings.remove(p);
								CONFIG.save();
								ctx.getSource().sendFeedback(Component.literal("Auto greeting" + ": removed \"" + StringArgumentType.getString(ctx, "player") + "\"."));
								return 1;
							}
						}
						ctx.getSource().sendFeedback(Component.literal("Auto greeting" + ": no entry found \"" + StringArgumentType.getString(ctx, "player") + "\"."));
						return 1;
					}).then(argument("message", StringArgumentType.string()).suggests(new ListedProvider(true)).executes(ctx -> {
						for (Pair<String, ArrayList<String>> p : CONFIG.otherGreetings) {
							if (p.getD().contains(StringArgumentType.getString(ctx, "player"))){
								if (p.getL().contains(StringArgumentType.getString(ctx, "message"))){
                                    p.getL().removeIf(h -> Objects.equals(h, StringArgumentType.getString(ctx, "message")));
									ctx.getSource().sendFeedback(Component.literal("Auto greeting" + ": removed \"" + StringArgumentType.getString(ctx, "message") + "\" from \""+ StringArgumentType.getString(ctx, "player") +"\"."));
									CONFIG.save();
									return 1;
								}
								ctx.getSource().sendFeedback(Component.literal("Auto greeting" + ": no entry found \"" + StringArgumentType.getString(ctx, "message") + "\" in \""+ StringArgumentType.getString(ctx, "player") + "\"."));
								return 1;
							}
						}
						ctx.getSource().sendFeedback(Component.literal("Auto greeting" + ": no entry found \"" + StringArgumentType.getString(ctx, "player") + "\"."));
						return 1;
					})))

				.then(literal("@all")
					.executes(ctx -> {
						if (CONFIG.otherGreetings.isEmpty()) {
							ctx.getSource().sendFeedback(Component.literal("Auto greeting" + " is already empty."));
							return 1;
						}
						CONFIG.otherGreetings.clear();
						CONFIG.save();
						ctx.getSource().sendFeedback(Component.literal("Auto greeting" + ": all entries cleared."));
						return 1;
					})
				)
			)

			.then(literal("list")
				.executes(ctx -> {
					sendPair(ctx.getSource(), CONFIG.otherGreetings);
					return 1;
				})
			);
	}

	@SuppressWarnings("null")
	@Override
	public void onInitializeClient() {
		AutoGreetingClientDelay.init();
		TOGGLE_KEY = KeyMappingHelper.registerKeyMapping(
				new KeyMapping(
						"config.playerhighlighter.toggle",
						InputConstants.Type.KEYBOARD,
						InputConstants.KEY_I,
						CATEGORY
				)
		);

		HOLD_KEY = KeyMappingHelper.registerKeyMapping(
				new KeyMapping(
						"config.playerhighlighter.hold",
						InputConstants.Type.KEYBOARD,
						InputConstants.KEY_TAB,
						CATEGORY
				)
		);

		DIR_KEY = KeyMappingHelper.registerKeyMapping(
				new KeyMapping(
						"config.playerhighlighter.dir",
						InputConstants.Type.KEYBOARD,
						0,
						CATEGORY
				)
		);

		ICON_KEY = KeyMappingHelper.registerKeyMapping(
				new KeyMapping(
						"config.playerhighlighter.icon",
						InputConstants.Type.KEYBOARD,
						0,
						CATEGORY
				)
		);

		ClientTickEvents.END_CLIENT_TICK.register(_ -> {
			while (TOGGLE_KEY.consumeClick()) {
				CONFIG.keepHighlighted = !CONFIG.keepHighlighted;
				CONFIG.save();
			}
			while (DIR_KEY.consumeClick()) {
				CONFIG.showDirections = !CONFIG.showDirections;
				CONFIG.save();
			}
			while (ICON_KEY.consumeClick()) {
				CONFIG.showIcon = !CONFIG.showIcon;
				CONFIG.save();
			}
		});

		HudElementRegistry.attachElementBefore(
				VanillaHudElements.MISC_OVERLAYS,
				Identifier.fromNamespaceAndPath(MOD_ID, "hud"),
                PlayerHighlighterHud::render
		);

		HudIconRenderer.register();

		ClientPlayConnectionEvents.JOIN.register((_, _, _) -> {
			LarsModClientMod.joinWorldAt = System.currentTimeMillis();
			AutoGreetingClientDelay.resetPlayerTracking();
			if (!CONFIG.selfEnabled) {
				return;
			}

			AutoGreetingClientDelay.greetSelfAfter1Second();
		});

		ClientCommandRegistrationCallback.EVENT.register((dispatcher, _) -> dispatcher.register(literal("larsmod")
		.then(literal("autogreet")
            .then(literal("self")
                    .executes(ctx -> {
						ctx.getSource().sendFeedback(Component.translatable("command.autogreet.general", Component.translatable("command.autogreet.self_greeting", Component.translatable("command.status", (CONFIG.selfEnabled ? Component.translatable("on") : Component.translatable("off"))))));
                        return 1;
                    })

                    .then(literal("enable").executes(ctx -> {
                        CONFIG.selfEnabled = true;
                        CONFIG.save();
						ctx.getSource().sendFeedback(Component.translatable("command.autogreet.general", Component.translatable("command.autogreet.self_greeting", Component.translatable("on"))));
                        return 1;
                    }))

                    .then(literal("disable").executes(ctx -> {
                        CONFIG.selfEnabled = false;
                        CONFIG.save();
						ctx.getSource().sendFeedback(Component.translatable("command.autogreet.general", Component.translatable("command.autogreet.self_greeting", Component.translatable("off"))));
                        return 1;
                    }))

                    .then(literal("toggle").executes(ctx -> {
                        CONFIG.selfEnabled = !CONFIG.selfEnabled;
                        CONFIG.save();
						ctx.getSource().sendFeedback(Component.translatable("command.autogreet.general", Component.translatable("command.autogreet.self_greeting", Component.translatable("command.toggle", (CONFIG.selfEnabled ? Component.translatable("on") : Component.translatable("off"))))));
                        return 1;
                    }))


                .then(buildStringListNode())
            )
            .then(literal("other")

                    .executes(ctx -> {
                        ctx.getSource().sendFeedback(Component.translatable("command.autogreet.general", Component.translatable("command.autogreet.other_greeting", Component.translatable("command.status", (CONFIG.otherEnabled ? Component.translatable("on") : Component.translatable("off"))))));
                        return 1;
                    })

                    .then(literal("enable").executes(ctx -> {
                        CONFIG.otherEnabled = true;
                        CONFIG.save();
                        ctx.getSource().sendFeedback(Component.translatable("command.autogreet.general", Component.translatable("command.autogreet.other_greeting", Component.translatable("on"))));
                        return 1;
                    }))

                    .then(literal("disable").executes(ctx -> {
                        CONFIG.otherEnabled = false;
                        CONFIG.save();
                        ctx.getSource().sendFeedback(Component.translatable("command.autogreet.general", Component.translatable("command.autogreet.other_greeting", Component.translatable("off"))));
                        return 1;
                    }))

                    .then(literal("toggle").executes(ctx -> {
						
                        CONFIG.otherEnabled = !CONFIG.otherEnabled;
                        CONFIG.save();
                        ctx.getSource().sendFeedback(Component.translatable("command.autogreet.general", Component.translatable("command.autogreet.other_greeting", Component.translatable("command.toggle", (CONFIG.otherEnabled ? Component.translatable("on") : Component.translatable("off"))))));
                        return 1;
                    }))

                .then(buildStringPairNode()
            ))).then(literal("playerHighlighter")
						.then(literal("track").executes(ctx->{
							if (Objects.equals(CONFIG.trackPlayer, "")){
								ctx.getSource().sendFeedback(Component.translatable("command.playerhighlighter.general", Component.translatable("command.not_tracking")));
								return 1;
							}
							ctx.getSource().sendFeedback(Component.translatable("command.playerhighlighter.general", Component.translatable("command.tracking.status",CONFIG.trackPlayer)));
							return 1;
						}).then(argument("player", StringArgumentType.word()).suggests(new PlayerSuggestionProvider()).executes(ctx->{
							CONFIG.trackPlayer = StringArgumentType.getString(ctx, "player");
							CONFIG.save();
							ctx.getSource().sendFeedback(Component.translatable("command.playerhighlighter.general", Component.translatable("command.start_tracking", CONFIG.trackPlayer)));
							return 1;
						})).then(literal("stop").executes(ctx->{
							String prev = CONFIG.trackPlayer;
							CONFIG.trackPlayer = "";
							CONFIG.save();
							ctx.getSource().sendFeedback(Component.translatable("command.playerhighlighter.general", Component.translatable("command.stop_tracking", prev)));
							return 1;
						})))
						.then(literal("keepHighlighted")
								.executes(ctx -> {
									ctx.getSource().sendFeedback(Component.translatable("command.playerhighlighter.general", Component.translatable("command.playerhighlighter.toggle", Component.translatable("command.status",CONFIG.keepHighlighted ? Component.translatable("on") : Component.translatable("off")))));
									return 1;
								})
										.then(literal("enable").executes(ctx -> {
											CONFIG.keepHighlighted = true;
											CONFIG.save();
											ctx.getSource().sendFeedback(Component.translatable("command.playerhighlighter.general", Component.translatable("command.playerhighlighter.toggle", Component.translatable("on"))));
											return 1;
										}))
										.then(literal("disable").executes(ctx -> {
											CONFIG.keepHighlighted = false;
											CONFIG.save();
											ctx.getSource().sendFeedback(Component.translatable("command.playerhighlighter.general", Component.translatable("command.playerhighlighter.toggle", Component.translatable("off"))));
											return 1;
										}))
										.then(literal("toggle").executes(ctx -> {
											CONFIG.keepHighlighted = !CONFIG.keepHighlighted;
											CONFIG.save();
											ctx.getSource().sendFeedback(Component.translatable("command.playerhighlighter.general", Component.translatable("command.playerhighlighter.toggle", Component.translatable("command.status", (CONFIG.keepHighlighted ? Component.translatable("on"): Component.translatable("off"))))));
											return 1;
										})))
						.then(literal("showDirections")
										.executes(ctx -> {
											ctx.getSource().sendFeedback(Component.translatable("command.playerhighlighter.general", Component.translatable("command.playerhighlighter.dir", Component.translatable("command.status",CONFIG.showDirections ? Component.translatable("on") : Component.translatable("off")))));
											return 1;
										})
										.then(literal("enable").executes(ctx -> {
											CONFIG.showDirections = true;
											CONFIG.save();
											ctx.getSource().sendFeedback(Component.translatable("command.playerhighlighter.general", Component.translatable("command.playerhighlighter.dir", Component.translatable("on"))));
											return 1;
										}))
										.then(literal("disable").executes(ctx -> {
											CONFIG.showDirections = false;
											CONFIG.save();
											ctx.getSource().sendFeedback(Component.translatable("command.playerhighlighter.general", Component.translatable("command.playerhighlighter.dir", Component.translatable("off"))));
											return 1;
										}))
										.then(literal("toggle").executes(ctx -> {
											CONFIG.showDirections = !CONFIG.showDirections;
											CONFIG.save();
											ctx.getSource().sendFeedback(Component.translatable("command.playerhighlighter.general", Component.translatable("command.playerhighlighter.dir", Component.translatable("command.status", (CONFIG.showDirections ? Component.translatable("on"): Component.translatable("off"))))));
											return 1;
										})))
						.then(literal("showIcon")
								.executes(ctx -> {
									ctx.getSource().sendFeedback(Component.translatable("command.playerhighlighter.general", Component.translatable("command.playerhighlighter.icon", Component.translatable("command.status",CONFIG.showIcon ? Component.translatable("on") : Component.translatable("off")))));
											return 1;
										})
										.then(literal("enable").executes(ctx -> {
											CONFIG.showIcon = true;
											CONFIG.save();
											ctx.getSource().sendFeedback(Component.translatable("command.playerhighlighter.general", Component.translatable("command.playerhighlighter.icon", Component.translatable("on"))));
											return 1;
										}))
										.then(literal("disable").executes(ctx -> {
											CONFIG.showIcon = false;
											CONFIG.save();
											ctx.getSource().sendFeedback(Component.translatable("command.playerhighlighter.general", Component.translatable("command.playerhighlighter.icon", Component.translatable("off"))));
											return 1;
										}))
										.then(literal("toggle").executes(ctx -> {
											CONFIG.showIcon = !CONFIG.showIcon;
											CONFIG.save();
											ctx.getSource().sendFeedback(Component.translatable("command.playerhighlighter.general", Component.translatable("command.playerhighlighter.icon", Component.translatable("command.status", (CONFIG.showIcon ? Component.translatable("on"): Component.translatable("off"))))));
											return 1;
										}))))
				));
		LOGGER.info("[LarsMod] Client initialized");
	}
}
