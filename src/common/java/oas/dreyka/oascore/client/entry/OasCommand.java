package oas.dreyka.oascore.client.entry;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import oas.dreyka.oascore.client.game.GameScreens;
import oas.dreyka.oascore.client.screen.ConfigScreen;
import oas.dreyka.oascore.client.sync.ClientSync;
import oas.dreyka.oascore.config.ConfigRegistry;
import oas.dreyka.oascore.config.ModSettings;

/** The client command /oas, alone or with the mod to show. S is what the loader calls the player who types. */
public final class OasCommand {
    private static final String MOD = "mod";

    private OasCommand() {
    }

    public static <S> LiteralArgumentBuilder<S> tree(ConfigRegistry registry, BiConsumer<S, Component> errors) {
        return LiteralArgumentBuilder.<S>literal("oas")
            .executes(context -> open(context.getSource(), errors, registry, ""))
            .then(RequiredArgumentBuilder.<S, String>argument(MOD, StringArgumentType.word())
                .suggests((context, builder) -> suggest(registry, builder))
                .executes(context -> open(context.getSource(), errors, registry, StringArgumentType.getString(context, MOD))));
    }

    private static CompletableFuture<Suggestions> suggest(ConfigRegistry registry, SuggestionsBuilder builder) {
        String typed = builder.getRemaining().toLowerCase(Locale.ROOT);
        modIds(registry).stream().filter(modId -> modId.startsWith(typed)).forEach(builder::suggest);
        return builder.buildFuture();
    }

    private static <S> int open(S source, BiConsumer<S, Component> errors, ConfigRegistry registry, String modId) {
        if (!modId.isEmpty() && !modIds(registry).contains(modId)) {
            errors.accept(source, Component.translatable("oascore.command.unknown_mod", modId));
            return 0;
        }
        Minecraft client = Minecraft.getInstance();
        Optional<String> refusal = OpenRights.refusal(client, registry);
        if (refusal.isPresent()) {
            errors.accept(source, Component.translatable(refusal.get()));
            return 0;
        }
        // Later, once the chat has closed itself: it would close this screen instead.
        ClientSync.ticks().execute(() -> GameScreens.open(new ConfigScreen(null, modId)));
        return 1;
    }

    private static List<String> modIds(ConfigRegistry registry) {
        return registry.registered().stream().map(ModSettings::modId).toList();
    }
}
