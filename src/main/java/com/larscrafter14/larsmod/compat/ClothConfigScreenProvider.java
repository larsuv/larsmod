package com.larscrafter14.larsmod.compat;

import java.util.ArrayList;
import java.util.Optional;
import java.util.stream.Collectors;

import com.google.common.collect.Lists;
import com.larscrafter14.larsmod.LarsModClientConfig;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import me.shedaniel.clothconfig2.gui.entries.MultiElementListEntry;
import me.shedaniel.clothconfig2.gui.entries.NestedListListEntry;
import me.shedaniel.clothconfig2.impl.builders.DropdownMenuBuilder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.chat.Component;
import net.neoforged.fml.ModContainer;

public final class ClothConfigScreenProvider {
	public static class Pair<D, L> {
		D d;
		L l;
		public Pair(D d, L l) {
			this.d = d;
			this.l = l;
		}

        public static Pair<String, ArrayList<String>> of(String key, ArrayList<String> greetings) {
            return new Pair<>(key, greetings);
        }

        public D getD() {
			return d;
		}
		public L getL() {
			return l;
		}
	}
	private ClothConfigScreenProvider() {
	}

	@SuppressWarnings("null")
	public static Screen create(final ModContainer mod, Screen parent) {

		ConfigBuilder builder = ConfigBuilder.create()
			.setParentScreen(parent)
			.setTitle(Component.translatable("config.category.larsmod.general"));

		ConfigEntryBuilder eb = builder.entryBuilder();


		ConfigCategory highlight = builder.getOrCreateCategory(Component.translatable("config.category.playerhighlighter"));
		highlight.addEntry(eb.startStrField(Component.translatable("config.playerhighlighter.tracked_player"), LarsModClientConfig.trackPlayer.get())
				.setDefaultValue("")
				.setSaveConsumer(v -> {LarsModClientConfig.trackPlayer.set(v); LarsModClientConfig.trackPlayer.save();})
				.build());

		highlight.addEntry(eb.startBooleanToggle(Component.translatable("config.playerhighlighter.toggle"), LarsModClientConfig.keepHighlighted.getAsBoolean())
				.setDefaultValue(false)
				.setSaveConsumer(v -> {LarsModClientConfig.keepHighlighted.set(v); LarsModClientConfig.keepHighlighted.save();})
				.build());

		highlight.addEntry(eb.startBooleanToggle(Component.translatable("config.playerhighlighter.dir"), LarsModClientConfig.showDirections.getAsBoolean())
				.setDefaultValue(false)
				.setSaveConsumer(v -> {LarsModClientConfig.showDirections.set(v); LarsModClientConfig.showDirections.save();})
				.build());
		highlight.addEntry(eb.startBooleanToggle(Component.translatable("config.playerhighlighter.icon"), LarsModClientConfig.showIcon.getAsBoolean())
				.setDefaultValue(true)
				.setSaveConsumer(v -> {LarsModClientConfig.showIcon.set(v); LarsModClientConfig.showIcon.save();})
				.build());

		ConfigCategory self = builder.getOrCreateCategory(Component.translatable("config.category.autogreet.self"));
		self.addEntry(eb.startBooleanToggle(Component.translatable("on"), LarsModClientConfig.selfEnabled.getAsBoolean())
			.setDefaultValue(true)
			.setSaveConsumer(v -> {LarsModClientConfig.selfEnabled.set(v); LarsModClientConfig.selfEnabled.save();})
			.build());

		self.addEntry(eb.startStrList(Component.translatable("config.autogreet.greetings"), new ArrayList<>(LarsModClientConfig.selfGreetings.get()))
			.setDefaultValue(new ArrayList<>())
			.setSaveConsumer(v -> {LarsModClientConfig.selfGreetings.set(v); LarsModClientConfig.selfGreetings.save();})
			.build());

		Minecraft client = Minecraft.getInstance();
		ClientLevel world = client.level;
		ConfigCategory other = builder.getOrCreateCategory(Component.translatable("config.category.autogreet.other"));
		other.addEntry(eb.startBooleanToggle(Component.translatable("on"), LarsModClientConfig.otherEnabled.getAsBoolean())
			.setDefaultValue(true)
			.setSaveConsumer(v -> {LarsModClientConfig.otherEnabled.set(v); LarsModClientConfig.otherEnabled.save();})
			.build());

		other.addEntry(new NestedListListEntry<Pair<String, ArrayList<String>>, MultiElementListEntry<Pair<String, ArrayList<String>>>>(
			Component.translatable("config.autogreet.other.greetings"),
				LarsModClientConfig.getOtherGreetingsParsed(),
			true,
			Optional::empty,
                LarsModClientConfig::setOtherGreetingsParsed,
			() -> Lists.newArrayList(new Pair<>(world != null && !world.players().isEmpty() ? world.players().getFirst().getName().getString() : "all", new ArrayList<>())),
			eb.getResetButtonKey(), 
			true,
			true,
			(elem, _) -> {
				if (elem == null) {
					@SuppressWarnings("null")
					Pair<String, ArrayList<String>> NewElem = new Pair<>(world != null && !world.players().isEmpty() ? world.players().getFirst().getName().getString() : "", new ArrayList<>());
					return new MultiElementListEntry<>(Component.translatable("config.autogreet.other.player_greetings"), NewElem,
					Lists.newArrayList(
						eb.startDropdownMenu(Component.translatable("player"), DropdownMenuBuilder.TopCellElementBuilder.of(NewElem.getD(), Object::toString), DropdownMenuBuilder.CellCreatorBuilder.of())
							.setDefaultValue("")
							.setSelections(world == null ? Lists.newArrayList("all") : world.players().stream().map(player -> player.getName().getString()).collect(Collectors.toList()))
							.setSaveConsumer(value -> NewElem.d = value)
							.build(),
						eb.startStrList(Component.translatable("config.autogreet.other.greetings"), NewElem.getL())
						.setDefaultValue(new ArrayList<>())
							.setSaveConsumer(value -> {
								NewElem.l.clear();
								NewElem.l.addAll(value);
							})
							.build()),
					true);
				} else {
				return new MultiElementListEntry<>(Component.translatable("config.autogreet.other.player_greetings"), elem,
					Lists.newArrayList(
						eb.startDropdownMenu(Component.translatable("player"), DropdownMenuBuilder.TopCellElementBuilder.of(elem.getD(), Object::toString), DropdownMenuBuilder.CellCreatorBuilder.of())
							.setDefaultValue("")
							.setSelections(world == null ? Lists.newArrayList("") : world.players().stream().map(player -> player.getName().getString()).collect(Collectors.toList()))
							.setSaveConsumer(value -> elem.d = value)
							.build(),
						eb.startStrList(Component.translatable("config.autogreet.other.greetings"), elem.getL())
							.setDefaultValue(new ArrayList<>())
							.setSaveConsumer(value -> {
								elem.l.clear();
								elem.l.addAll(value);
							})
							.build()),
					true);
				}
			}




		));
		return builder.build();
	}
}