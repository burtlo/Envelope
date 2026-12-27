package io.github.mortuusars.envelope.command.suggestion;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.MinecraftServer;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.commands.suggestions.ServerOnlyCustomSuggestion;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import io.github.mortuusars.envelope.world.mail.address.Address;
import io.github.mortuusars.envelope.world.mail.MailService;
import net.minecraft.commands.CommandSourceStack;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;

public class AddressSuggestions implements ServerOnlyCustomSuggestion {
    private final @Nullable Address.Type type;

    protected AddressSuggestions(@Nullable Address.Type type) {
        this.type = type;
    }

    public static SuggestionProvider<CommandSourceStack> all() {
        return new AddressSuggestions(null).toBrigadier();
    }

    public static SuggestionProvider<CommandSourceStack> block() {
        return new AddressSuggestions(Address.Type.BLOCK).toBrigadier();
    }

    public static SuggestionProvider<CommandSourceStack> player() {
        return new AddressSuggestions(Address.Type.PLAYER).toBrigadier();
    }

    public static SuggestionProvider<CommandSourceStack> service() {
        return new AddressSuggestions(Address.Type.SERVICE).toBrigadier();
    }

    @Override
    public CompletableFuture<Suggestions> generate(MinecraftServer server, CommandContext<? extends SuggestionContext> context, SuggestionsBuilder builder) {
        ServerLevel level = context.getSource().level() instanceof ServerLevel serverLevel ? serverLevel : server.overworld();
        MailService mailService = level.getEnvelopeMailService();
        Stream<String> addresses = mailService.getKnownAddressesOfType(type).stream()
              .map(address -> address.getString().indexOf(" ") > 0
                    ? "\"" + address.getString() + "\""
                    : address.getString());
        return SuggestionContext.suggest(addresses, builder);
    }
}
