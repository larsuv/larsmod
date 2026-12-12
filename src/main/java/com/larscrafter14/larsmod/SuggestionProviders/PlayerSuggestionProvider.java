package com.larscrafter14.larsmod.SuggestionProviders;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.minecraft.commands.suggestions.SerializableCustomSuggestion;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.NonNull;

public class PlayerSuggestionProvider
        implements SerializableCustomSuggestion {

    private final List<String> list = new ArrayList<>();
    private static final PlayerSuggestionProvider INSTANCE = new PlayerSuggestionProvider();
    public static final SerializableCustomSuggestion.Type<PlayerSuggestionProvider> TYPE =
            SerializableCustomSuggestion.singletonType(INSTANCE);

    public PlayerSuggestionProvider(List<String> h) {
        this.list.addAll(h);
    }

    public PlayerSuggestionProvider() {}

    @Override
    public SerializableCustomSuggestion.@NonNull Type<PlayerSuggestionProvider> type() {
        // Return the suggestion type.
        return TYPE;
    }

    @Override
    public @NonNull CompletableFuture<Suggestions> generate(@NonNull CommandContext<? extends SuggestionContext> context, @NonNull SuggestionsBuilder builder) throws CommandSyntaxException {
        Level level = context.getSource().level();
        assert level != null;
        level.players().forEach(player ->
                builder.suggest(player.getGameProfile().name())
        );

        for (String h : list) {
            builder.suggest(h);
        }

        return builder.buildFuture();
    }
}