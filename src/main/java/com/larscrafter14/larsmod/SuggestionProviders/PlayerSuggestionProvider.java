package com.larscrafter14.larsmod.SuggestionProviders;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.minecraft.commands.CommandSourceStack;

public class PlayerSuggestionProvider
        implements SuggestionProvider<CommandSourceStack> {

    private final List<String> list = new ArrayList<>();

    public PlayerSuggestionProvider(List<String> h) {
        this.list.addAll(h);
    }

    public PlayerSuggestionProvider() {}

    @Override
    public CompletableFuture<Suggestions> getSuggestions(
            CommandContext<CommandSourceStack> context,
            SuggestionsBuilder builder
    ) {
        context.getSource().getLevel().players().forEach(player ->
                builder.suggest(player.getGameProfile().name())
        );

        for (String h : list) {
            builder.suggest(h);
        }

        return builder.buildFuture();
    }
}