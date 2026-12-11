package com.larscrafter14.testmod.client.SuggestionProviders;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;

import com.larscrafter14.testmod.client.LarsModClientMod;
import com.larscrafter14.testmod.client.compat.ClothConfigScreenProvider;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;

public class ListedProvider implements SuggestionProvider<FabricClientCommandSource> {
    private final boolean usePlayers;
    public ListedProvider(){
        this.usePlayers = true;
    }
    public ListedProvider(boolean p){
        this.usePlayers = !p;
    }
    @Override
    public CompletableFuture<Suggestions> getSuggestions(CommandContext<FabricClientCommandSource> context, SuggestionsBuilder builder) {

        // Thankfully, the ServerCommandSource has a method to get a list of player names.
        Collection<String> playerNames = LarsModClientMod.CONFIG.otherGreetings.stream().map(ClothConfigScreenProvider.Pair::getD).toList();
        if (usePlayers) {
            // Add all player names to the builder.
            for (String playerName : playerNames) {
                builder.suggest(playerName);
            }
        } else {
            Collection<ArrayList<String>> messagesList = LarsModClientMod.CONFIG.otherGreetings.stream().map((pair) -> {if (Objects.equals(pair.getD(), StringArgumentType.getString(context, "player"))){return pair.getL();}else {return null;}}).toList();
            for (ArrayList<String> messages : messagesList){
                for (String message : messages){
                    builder.suggest(message);
                }
            }
        }


        // Lock the suggestions after we've modified them.
        return builder.buildFuture();
    }
}