package com.larscrafter14.larsmod;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;

import com.larscrafter14.larsmod.SuggestionProviders.ListedProvider;
import com.larscrafter14.larsmod.SuggestionProviders.PlayerSuggestionProvider;
import com.larscrafter14.larsmod.compat.ClothConfigScreenProvider;
import com.mojang.brigadier.Command;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.commands.suggestions.CustomSuggestion;
import net.minecraft.commands.suggestions.SuggestionProviders;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.Lazy;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.VanillaGameEvent;
import net.neoforged.neoforge.event.entity.EntityEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.larscrafter14.larsmod.compat.ClothConfigScreenProvider.Pair;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;

import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

@Mod(value = LarsModClientMod.MOD_ID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = LarsModClientMod.MOD_ID, value = Dist.CLIENT)
public class LarsModClientMod{
	public static final String MOD_ID = "larsmod";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static long joinWorldAt = 0L;


	private static final KeyMapping.Category CATEGORY = new KeyMapping.Category(Identifier.fromNamespaceAndPath(MOD_ID, "general"));

	public static KeyMapping TOGGLE_KEY = new KeyMapping(
						"config.playerhighlighter.toggle",
						InputConstants.Type.KEYBOARD,
						InputConstants.KEY_I,
						CATEGORY
						);;
	public static KeyMapping HOLD_KEY = new KeyMapping(
			"config.playerhighlighter.hold",
			InputConstants.Type.KEYBOARD,
			InputConstants.KEY_TAB,
			CATEGORY
	);;
	public static KeyMapping DIR_KEY = new KeyMapping(
			"config.playerhighlighter.dir",
			InputConstants.Type.KEYBOARD,
			0,
			CATEGORY
	);;
	public static KeyMapping ICON_KEY = new KeyMapping(
			"config.playerhighlighter.icon",
			InputConstants.Type.KEYBOARD,
			0,
			CATEGORY
	);

	
	public static boolean areIconsShown() {
		return LarsModClientConfig.showIcon.getAsBoolean();
	}
	public static boolean isHighlightActive() {

		if (LarsModClientConfig.keepHighlighted.getAsBoolean()) {
			return true;
		}

		return HOLD_KEY != null && HOLD_KEY.isDown();
	}

	public static boolean areDirectionsShown(){
        return LarsModClientConfig.showDirections.getAsBoolean();
    }
	private static void sendList(
		CommandSourceStack src,
		List<String> list
	) {
		if (list.isEmpty()) {
			src.sendSystemMessage(Component.literal("Auto greeting" + ": <empty>"));
			return;
		}

		src.sendSystemMessage(Component.literal("Auto greeting" + ":"));

		int i = 1;
		for (String s : list) {
			src.sendSystemMessage(Component.literal(i++ + ". " + s));
		}
	}
	private static void sendPair(
		CommandSourceStack src,
		ArrayList<Pair<String, ArrayList<String>>> pair
	){
		if (pair.isEmpty()) {
			src.sendSystemMessage(Component.literal("Auto greeting" + ": <empty>"));
			return;
		}

		src.sendSystemMessage(Component.literal("Auto greeting" + ":"));

		AtomicInteger i = new AtomicInteger(1);
		for (Pair<String, ArrayList<String>> p : pair){
			src.sendSystemMessage(Component.literal(p.getD()));
			for (String s : p.getL()){ 
				src.sendSystemMessage(Component.literal(i.getAndIncrement() + ". " + s));
			}
		}
	}

	@SuppressWarnings("null")
	private static LiteralArgumentBuilder<CommandSourceStack> buildStringListNode(
	) {
		@SuppressWarnings("null")
		RequiredArgumentBuilder<CommandSourceStack, String> addArg = Commands.argument("message", StringArgument.string());
		addArg = addArg.executes(ctx -> {
			String msg = StringArgument.getString(ctx, "message");
			if (LarsModClientConfig.selfGreetings.get().contains(msg)) {
				ctx.getSource().sendSystemMessage(Component.literal("Auto greeting" + ": \"" + msg + "\" already exists."));
				return 1;
			}
			List<String> temp = LarsModClientConfig.selfGreetings.get();
			temp.add(msg);
			LarsModClientConfig.selfGreetings.set(temp);
			LarsModClientConfig.selfGreetings.save();
			ctx.getSource().sendSystemMessage(Component.literal("Auto greeting" + ": appended \"" + msg + "\"."));
			return 1;
		});
		
		

		return Commands.literal("message")
			.then(Commands.literal("add").then(addArg))

			.then(Commands.literal("remove")
				.executes(ctx -> {
					if (LarsModClientConfig.selfGreetings.get().isEmpty()) {
						ctx.getSource().sendSystemMessage(Component.literal("Auto greeting" + " is empty."));
						return 1;
					}
					List<String> temp = LarsModClientConfig.selfGreetings.get();
					temp.removeLast();
					LarsModClientConfig.selfGreetings.set(temp);
					LarsModClientConfig.selfGreetings.save();
					ctx.getSource().sendSystemMessage(Component.literal("Auto greeting" + ": removed last item."));
					return 1;
				})


				.then(Commands.literal("@all")
					.executes(ctx -> {
						if (LarsModClientConfig.selfGreetings.get().isEmpty()) {
							ctx.getSource().sendSystemMessage(Component.literal("Auto greeting" + " is already empty."));
							return 1;
						}
						LarsModClientConfig.selfGreetings.set(new ArrayList<>());
						LarsModClientConfig.selfGreetings.save();
						ctx.getSource().sendSystemMessage(Component.literal("Auto greeting" + ": all entries cleared."));
						return 1;
					})
				)
			)

			.then(Commands.literal("list")
				.executes(ctx -> {
					sendList(ctx.getSource(), LarsModClientConfig.selfGreetings.get());
					return 1;
				})
			);
	}

	private static LiteralArgumentBuilder<CommandSourceStack> buildStringPairNode(
	) {

		return Commands.literal("message")
			.then(Commands.literal("add").then(Commands.argument("player", StringArgument.word())
					//.suggests(new PlayerSuggestionProvider(List.of("all")))
					.then(Commands.argument("message", StringArgument.string()).executes(ctx -> {
				String msg = StringArgument.getString(ctx, "message");
				String playerName = StringArgument.getString(ctx, "player");
				if (LarsModClientConfig.otherGreetings.get().stream().anyMatch(p -> p.getD().contains(playerName))) {
					if (LarsModClientConfig.otherGreetings.get().stream().anyMatch(p -> p.getL().contains(msg))){
						ctx.getSource().sendSystemMessage(Component.literal("Auto greeting" + ": \"" + msg + "\" already exists for \"" + playerName + "\"."));
						return 1;
					}
					for (Pair<String, ArrayList<String>> p : LarsModClientConfig.otherGreetings.get()) {
						if (p.getD().contains(playerName)){
							ArrayList<String> h = p.getL();
							h.add(msg);
							ArrayList<Pair<String, ArrayList<String>>> temp = LarsModClientConfig.otherGreetings.get();
							temp.remove(p);
							temp.add(new Pair<>(p.getD(), h));
							LarsModClientConfig.otherGreetings.set(temp);
							LarsModClientConfig.otherGreetings.save();
							ctx.getSource().sendSystemMessage(Component.literal("Auto greeting" + ": appended \"" + msg + "\" to \"" + playerName + "\"."));
							return 1;
						}
					}
				}
				ArrayList<Pair<String, ArrayList<String>>> temp = LarsModClientConfig.otherGreetings.get();
				temp.add(new Pair<>(playerName, new ArrayList<>(Collections.singletonList(msg))));
				LarsModClientConfig.otherGreetings.set(temp);
				LarsModClientConfig.otherGreetings.save();
				ctx.getSource().sendSystemMessage(Component.literal("Auto greeting" + ": appended \"" + msg + "\" to \"" + playerName + "\"."));
				return 1;
			}).then(Commands.argument("index", IntegerArgument.integer()).executes(ctx -> {
						String msg = StringArgument.getString(ctx, "message");
						String playerName = StringArgument.getString(ctx, "player");
						int index = IntegerArgument.getInteger(ctx, "index");
						if (LarsModClientConfig.otherGreetings.get().stream().anyMatch(p -> p.getD().contains(playerName))) {
							if (LarsModClientConfig.otherGreetings.get().stream().anyMatch(p -> p.getL().contains(msg))){
								ctx.getSource().sendSystemMessage(Component.literal("Auto greeting" + ": \"" + msg + "\" already exists for \"" + playerName + "\"."));
								return 1;
							}
							for (Pair<String, ArrayList<String>> p : LarsModClientConfig.otherGreetings.get()) {
								if (p.getD().contains(playerName)){
									ArrayList<String> h = p.getL();
									h.add(index, msg);
									ArrayList<Pair<String, ArrayList<String>>> temp = LarsModClientConfig.otherGreetings.get();
									temp.remove(p);
									temp.add(new Pair<>(p.getD(), h));
									LarsModClientConfig.otherGreetings.set(temp);
									LarsModClientConfig.otherGreetings.save();
									ctx.getSource().sendSystemMessage(Component.literal("Auto greeting: appended \"" + msg + "\" to \"" + playerName + "\" at index " + index + "."));
									return 1;
								}
							}
						}
						ArrayList<Pair<String, ArrayList<String>>> temp = LarsModClientConfig.otherGreetings.get();
						temp.add(index, new Pair<>(playerName, new ArrayList<>(Collections.singletonList(msg))));
						LarsModClientConfig.otherGreetings.set(temp);
						LarsModClientConfig.otherGreetings.save();
						ctx.getSource().sendSystemMessage(Component.literal("Auto greeting" + ": appended \"" + msg + "\" to \"" + playerName + "\" at index " + index + "."));
						return 1;
					})))))

			.then(Commands.literal("remove")
					.then(Commands.argument("player", StringArgument.word())
							.suggests(new CustomSuggestion.BrigadierWrapper<>(new ListedProvider()))
							.executes(ctx->{
						for (Pair<String, ArrayList<String>> p : LarsModClientConfig.otherGreetings.get()) {
							if (p.getD().contains(StringArgument.getString(ctx, "player"))){
								ArrayList<Pair<String, ArrayList<String>>> temp = LarsModClientConfig.otherGreetings.get();
								temp.remove(p);
								LarsModClientConfig.otherGreetings.set(temp);
								LarsModClientConfig.otherGreetings.save();
								ctx.getSource().sendSystemMessage(Component.literal("Auto greeting" + ": removed \"" + StringArgument.getString(ctx, "player") + "\"."));
								return 1;
							}
						}
						ctx.getSource().sendSystemMessage(Component.literal("Auto greeting" + ": no entry found \"" + StringArgument.getString(ctx, "player") + "\"."));
						return 1;
					}).then(Commands.argument("message", StringArgument.string())
									.suggests(new CustomSuggestion.BrigadierWrapper<>(new ListedProvider(true)))
									.executes(ctx -> {
						for (Pair<String, ArrayList<String>> p : LarsModClientConfig.otherGreetings.get()) {
							if (p.getD().contains(StringArgument.getString(ctx, "player"))){
								if (p.getL().contains(StringArgument.getString(ctx, "message"))){
									ArrayList<String> h = p.getL();
									h.removeIf(k -> Objects.equals(k, StringArgument.getString(ctx, "message")));
									ArrayList<Pair<String, ArrayList<String>>> temp = LarsModClientConfig.otherGreetings.get();
									temp.remove(p);
									temp.add(new Pair<>(p.getD(), h));
									LarsModClientConfig.otherGreetings.set(temp);
									LarsModClientConfig.otherGreetings.save();
									ctx.getSource().sendSystemMessage(Component.literal("Auto greeting" + ": removed \"" + StringArgument.getString(ctx, "message") + "\" from \""+ StringArgument.getString(ctx, "player") +"\"."));
									return 1;
								}
								ctx.getSource().sendSystemMessage(Component.literal("Auto greeting" + ": no entry found \"" + StringArgument.getString(ctx, "message") + "\" in \""+ StringArgument.getString(ctx, "player") + "\"."));
								return 1;
							}
						}
						ctx.getSource().sendSystemMessage(Component.literal("Auto greeting" + ": no entry found \"" + StringArgument.getString(ctx, "player") + "\"."));
						return 1;
					})))

				.then(Commands.literal("@all")
					.executes(ctx -> {
						if (LarsModClientConfig.otherGreetings.get().isEmpty()) {
							ctx.getSource().sendSystemMessage(Component.literal("Auto greeting" + " is already empty."));
							return 1;
						}
						LarsModClientConfig.otherGreetings.set(new ArrayList<>());
						LarsModClientConfig.otherGreetings.save();
						ctx.getSource().sendSystemMessage(Component.literal("Auto greeting" + ": all entries cleared."));
						return 1;
					})
				)
			)

			.then(Commands.literal("list")
				.executes(ctx -> {
					sendPair(ctx.getSource(), LarsModClientConfig.otherGreetings.get());
					return 1;
				})
			);
	}

	@SubscribeEvent // on the game event bus only on the physical client
	public static void onClientTick(ClientTickEvent.Post event){
		while (TOGGLE_KEY.consumeClick()) {
			LarsModClientConfig.keepHighlighted.set(!LarsModClientConfig.keepHighlighted.getAsBoolean());
			LarsModClientConfig.keepHighlighted.save();
		}
		while (DIR_KEY.consumeClick()) {
			LarsModClientConfig.showDirections.set(!LarsModClientConfig.showDirections.getAsBoolean());
			LarsModClientConfig.showDirections.save();
		}
		while (ICON_KEY.consumeClick()) {
			LarsModClientConfig.showIcon.set(!LarsModClientConfig.showIcon.getAsBoolean());
			LarsModClientConfig.showIcon.save();
		}
	};


	@SubscribeEvent // on the mod event bus only on the physical client
	public static void registerBindings(RegisterKeyMappingsEvent event) {
		// Register category
		event.registerCategory(CATEGORY);

		// Register binding with category used
		event.register(TOGGLE_KEY);

		event.register(HOLD_KEY);

		event.register(DIR_KEY);

		event.register(ICON_KEY);
	}

	@SubscribeEvent
	public static void onJoin(PlayerEvent.PlayerLoggedInEvent event){
			LarsModClientMod.joinWorldAt = System.currentTimeMillis();
			AutoGreetingClientDelay.resetPlayerTracking();
			if (!LarsModClientConfig.selfEnabled.getAsBoolean()) {
				return;
			}

			AutoGreetingClientDelay.greetSelfAfter1Second();
	}

	@SubscribeEvent
	public static void registerLayers(RegisterGuiLayersEvent event) {
		event.registerBelow(
				VanillaGuiLayers.OVERLAY_MESSAGE,
				Identifier.fromNamespaceAndPath(MOD_ID, "hud"),
				PlayerHighlighterHud::render
		);
	}

	@SubscribeEvent
	public static void onClientSetup(FMLClientSetupEvent event) {
		LOGGER.info("[LarsMod] Client initialized");
	}
	@SubscribeEvent // on the game event bus
	public static void registerCommands(RegisterClientCommandsEvent event) {
		event.getDispatcher().register(
				Commands.literal("larsmod")
						.then(Commands.literal("autogreet")
								.then(Commands.literal("self")
										.executes(ctx -> {
											ctx.getSource().sendSystemMessage(Component.translatable("command.autogreet.general", Component.translatable("command.autogreet.self_greeting", Component.translatable("command.status", (LarsModClientConfig.selfEnabled.getAsBoolean() ? Component.translatable("on") : Component.translatable("off"))))));
											return 1;
										})

										.then(Commands.literal("enable").executes(ctx -> {
											LarsModClientConfig.selfEnabled.set(true);
											LarsModClientConfig.selfEnabled.save();
											ctx.getSource().sendSystemMessage(Component.translatable("command.autogreet.general", Component.translatable("command.autogreet.self_greeting", Component.translatable("on"))));
											return 1;
										}))
										.then(Commands.literal("disable").executes(ctx -> {
											LarsModClientConfig.selfEnabled.set(false);
											LarsModClientConfig.selfEnabled.save();
											ctx.getSource().sendSystemMessage(Component.translatable("command.autogreet.general", Component.translatable("command.autogreet.self_greeting", Component.translatable("off"))));
											return 1;
										}))

										.then(Commands.literal("toggle").executes(ctx -> {
											LarsModClientConfig.selfEnabled.set(!LarsModClientConfig.selfEnabled.getAsBoolean());
											LarsModClientConfig.selfEnabled.save();
											ctx.getSource().sendSystemMessage(Component.translatable("command.autogreet.general", Component.translatable("command.autogreet.self_greeting", Component.translatable("command.toggle", (LarsModClientConfig.selfEnabled.getAsBoolean() ? Component.translatable("on") : Component.translatable("off"))))));
											return 1;
										}))


										.then(buildStringListNode())
								)
								.then(Commands.literal("other")

										.executes(ctx -> {
											ctx.getSource().sendSystemMessage(Component.translatable("command.autogreet.general", Component.translatable("command.autogreet.other_greeting", Component.translatable("command.status", (LarsModClientConfig.otherEnabled.getAsBoolean() ? Component.translatable("on") : Component.translatable("off"))))));
											return 1;
										})

										.then(Commands.literal("enable").executes(ctx -> {
											LarsModClientConfig.otherEnabled.set(true);
											LarsModClientConfig.otherEnabled.save();
											ctx.getSource().sendSystemMessage(Component.translatable("command.autogreet.general", Component.translatable("command.autogreet.other_greeting", Component.translatable("on"))));
											return 1;
										}))

										.then(Commands.literal("disable").executes(ctx -> {
											LarsModClientConfig.otherEnabled.set(false);
											LarsModClientConfig.otherEnabled.save();
											ctx.getSource().sendSystemMessage(Component.translatable("command.autogreet.general", Component.translatable("command.autogreet.other_greeting", Component.translatable("off"))));
											return 1;
										}))

										.then(Commands.literal("toggle").executes(ctx -> {
											LarsModClientConfig.otherEnabled.set(!LarsModClientConfig.otherEnabled.getAsBoolean());
											LarsModClientConfig.otherEnabled.save();
											ctx.getSource().sendSystemMessage(Component.translatable("command.autogreet.general", Component.translatable("command.autogreet.other_greeting", Component.translatable("command.toggle", (LarsModClientConfig.otherEnabled.getAsBoolean() ? Component.translatable("on") : Component.translatable("off"))))));
											return 1;
										}))

										.then(buildStringPairNode()
										))).then(Commands.literal("playerHighlighter")
								.then(Commands.literal("track").executes(ctx->{
									if (Objects.equals(LarsModClientConfig.trackPlayer.get(), "")){
										ctx.getSource().sendSystemMessage(Component.translatable("command.playerhighlighter.general", Component.translatable("command.not_tracking")));
										return 1;
									}
									ctx.getSource().sendSystemMessage(Component.translatable("command.playerhighlighter.general", Component.translatable("command.tracking.status",LarsModClientConfig.trackPlayer)));
									return 1;
								}).then(Commands.argument("player", StringArgument.word())
										//.suggests(new PlayerSuggestionProvider())
										.executes(ctx->{
									LarsModClientConfig.trackPlayer.set(StringArgument.getString(ctx, "player"));
									LarsModClientConfig.trackPlayer.save();
									ctx.getSource().sendSystemMessage(Component.translatable("command.playerhighlighter.general", Component.translatable("command.start_tracking", LarsModClientConfig.trackPlayer)));
									return 1;
								})).then(Commands.literal("stop").executes(ctx->{
									String prev = LarsModClientConfig.trackPlayer.get();
									LarsModClientConfig.trackPlayer.set("");
									LarsModClientConfig.trackPlayer.save();
									ctx.getSource().sendSystemMessage(Component.translatable("command.playerhighlighter.general", Component.translatable("command.stop_tracking", prev)));
									return 1;
								})))
								.then(Commands.literal("keepHighlighted")
										.executes(ctx -> {
											ctx.getSource().sendSystemMessage(Component.translatable("command.playerhighlighter.general", Component.translatable("command.playerhighlighter.toggle", Component.translatable("command.status",LarsModClientConfig.keepHighlighted.getAsBoolean() ? Component.translatable("on") : Component.translatable("off")))));
											return 1;
										})
										.then(Commands.literal("enable").executes(ctx -> {
											LarsModClientConfig.keepHighlighted.set(true);
											LarsModClientConfig.keepHighlighted.save();
											ctx.getSource().sendSystemMessage(Component.translatable("command.playerhighlighter.general", Component.translatable("command.playerhighlighter.toggle", Component.translatable("on"))));
											return 1;
										}))
										.then(Commands.literal("disable").executes(ctx -> {
											LarsModClientConfig.keepHighlighted.set(false);
											LarsModClientConfig.keepHighlighted.save();
											ctx.getSource().sendSystemMessage(Component.translatable("command.playerhighlighter.general", Component.translatable("command.playerhighlighter.toggle", Component.translatable("off"))));
											return 1;
										}))
										.then(Commands.literal("toggle").executes(ctx -> {
											LarsModClientConfig.keepHighlighted.set(!LarsModClientConfig.keepHighlighted.getAsBoolean());
											LarsModClientConfig.keepHighlighted.save();
											ctx.getSource().sendSystemMessage(Component.translatable("command.playerhighlighter.general", Component.translatable("command.playerhighlighter.toggle", Component.translatable("command.status", (LarsModClientConfig.keepHighlighted.getAsBoolean() ? Component.translatable("on"): Component.translatable("off"))))));
											return 1;
										})))
								.then(Commands.literal("showDirections")
										.executes(ctx -> {
											ctx.getSource().sendSystemMessage(Component.translatable("command.playerhighlighter.general", Component.translatable("command.playerhighlighter.dir", Component.translatable("command.status",LarsModClientConfig.showDirections.getAsBoolean() ? Component.translatable("on") : Component.translatable("off")))));
											return 1;
										})
										.then(Commands.literal("enable").executes(ctx -> {
											LarsModClientConfig.showDirections.set(true);
											LarsModClientConfig.showDirections.save();
											ctx.getSource().sendSystemMessage(Component.translatable("command.playerhighlighter.general", Component.translatable("command.playerhighlighter.dir", Component.translatable("on"))));
											return 1;
										}))
										.then(Commands.literal("disable").executes(ctx -> {
											LarsModClientConfig.showDirections.set(false);
											LarsModClientConfig.showDirections.save();
											ctx.getSource().sendSystemMessage(Component.translatable("command.playerhighlighter.general", Component.translatable("command.playerhighlighter.dir", Component.translatable("off"))));
											return 1;
										}))
										.then(Commands.literal("toggle").executes(ctx -> {
											LarsModClientConfig.showDirections.set(!LarsModClientConfig.showDirections.getAsBoolean());
											LarsModClientConfig.showDirections.save();
											ctx.getSource().sendSystemMessage(Component.translatable("command.playerhighlighter.general", Component.translatable("command.playerhighlighter.dir", Component.translatable("command.status", (LarsModClientConfig.showDirections.getAsBoolean() ? Component.translatable("on"): Component.translatable("off"))))));
											return 1;
										})))
								.then(Commands.literal("showIcon")
										.executes(ctx -> {
											ctx.getSource().sendSystemMessage(Component.translatable("command.playerhighlighter.general", Component.translatable("command.playerhighlighter.icon", Component.translatable("command.status",LarsModClientConfig.showIcon.getAsBoolean() ? Component.translatable("on") : Component.translatable("off")))));
											return 1;
										})
										.then(Commands.literal("enable").executes(ctx -> {
											LarsModClientConfig.showIcon.set(true);
											LarsModClientConfig.showIcon.save();
											ctx.getSource().sendSystemMessage(Component.translatable("command.playerhighlighter.general", Component.translatable("command.playerhighlighter.icon", Component.translatable("on"))));
											return 1;
										}))
										.then(Commands.literal("disable").executes(ctx -> {
											LarsModClientConfig.showIcon.set(false);
											LarsModClientConfig.showIcon.save();
											ctx.getSource().sendSystemMessage(Component.translatable("command.playerhighlighter.general", Component.translatable("command.playerhighlighter.icon", Component.translatable("off"))));
											return 1;
										}))
										.then(Commands.literal("toggle").executes(ctx -> {
											LarsModClientConfig.showIcon.set(!LarsModClientConfig.showIcon.getAsBoolean());
											LarsModClientConfig.showIcon.save();
											ctx.getSource().sendSystemMessage(Component.translatable("command.playerhighlighter.general", Component.translatable("command.playerhighlighter.icon", Component.translatable("command.status", (LarsModClientConfig.showIcon.getAsBoolean() ? Component.translatable("on"): Component.translatable("off"))))));
											return 1;
										}))))
		);
	}
}