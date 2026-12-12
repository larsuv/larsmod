package com.larscrafter14.larsmod.SuggestionProviders;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;

import com.larscrafter14.larsmod.LarsModClientConfig;
import com.larscrafter14.larsmod.compat.ClothConfigScreenProvider;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientSuggestionContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.suggestions.SerializableCustomSuggestion;
import net.minecraft.commands.suggestions.SuggestionContext;

public class ListedProvider implements SerializableCustomSuggestion {
    private final boolean usePlayers;
    private static final ListedProvider INSTANCE = new ListedProvider();
    public static final SerializableCustomSuggestion.Type<ListedProvider> TYPE =
            SerializableCustomSuggestion.singletonType(INSTANCE);
    public ListedProvider(){
        this.usePlayers = true;
    }
    public ListedProvider(boolean p){
        this.usePlayers = !p;
    }
    @Override
    public SerializableCustomSuggestion.Type<ListedProvider> type() {
        // Return the suggestion type.
        return TYPE;
    }
    @Override
    public CompletableFuture<Suggestions> generate(CommandContext<? extends SuggestionContext> context, SuggestionsBuilder builder) throws CommandSyntaxException {

        // Thankfully, the ServerCommandSource has a method to get a list of player names.
        Collection<String> playerNames = LarsModClientConfig.otherGreetings.get().stream().map(ClothConfigScreenProvider.Pair::getD).toList();
        if (usePlayers) {
            // Add all player names to the builder.
            for (String playerName : playerNames) {
                builder.suggest(playerName);
            }
        } else {
            Collection<ArrayList<String>> messagesList = LarsModClientConfig.otherGreetings.get().stream().map((pair) -> {if (Objects.equals(pair.getD(), StringArgumentType.getString(context, "player"))){return pair.getL();}else {return null;}}).toList();
            for (ArrayList<String> messages : messagesList){
                for (String message : messages){
                    builder.suggest(message);
                }
            }
        }


        // Lock the suggestions after we've modified them.
        return SuggestionContext.suggestResource(Stream.empty(), builder);

    }
    public static SuggestionProvider<CommandSourceStack> suggestItemModels() {
        // Getting the argument type is done by calling `SerializableCustomSuggestion#toBrigadier`.
        // If your argument has parameters in its constructor, you would add them to this
        // method and then call `toBrigadier` on the constructed argument.
        return INSTANCE.toBrigadier();
    }
}