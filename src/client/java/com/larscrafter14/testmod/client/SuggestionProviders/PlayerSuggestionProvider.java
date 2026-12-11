package com.larscrafter14.testmod.client.SuggestionProviders;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import org.jspecify.annotations.NonNull;

public class PlayerSuggestionProvider implements SuggestionProvider<FabricClientCommandSource> {
    private final ArrayList<String> list = new ArrayList<>();
    public PlayerSuggestionProvider(@NonNull List<String> h){
        this.list.addAll(h);
    }
    public PlayerSuggestionProvider(){
    }
    @Override
    public CompletableFuture<Suggestions> getSuggestions(CommandContext<FabricClientCommandSource> context, SuggestionsBuilder builder) {
        FabricClientCommandSource source = context.getSource();

        // Thankfully, the ServerCommandSource has a method to get a list of player names.
        Collection<String> playerNames = source.onlinePlayerNames();
        // Add the all suggestion to make it clear that that's an option
        // Add all player names to the builder.
        for (String playerName : playerNames) {
            builder.suggest(playerName);
        }
        for (String h : list){
            builder.suggest(h);
        }

        // Lock the suggestions after we've modified them.
        return builder.buildFuture();
    }
}