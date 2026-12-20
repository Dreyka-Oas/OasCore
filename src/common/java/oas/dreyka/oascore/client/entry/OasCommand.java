package oas.dreyka.oascore.client.entry;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.tree.ArgumentCommandNode;
import java.util.List;
import java.util.Optional;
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
        LiteralArgumentBuilder<S> oas = LiteralArgumentBuilder.<S>literal("oas")
            .executes(context -> open(context.getSource(), errors, registry, ""));
        // Each mod is a word of the command, which the game completes by itself. From 26.4 it refuses suggestions that
        // are not of its own types, and NeoForge then lets nobody into a world.
        List<String> known = modIds(registry);
        for (String modId : known) {
            oas.then(LiteralArgumentBuilder.<S>literal(modId)
                .executes(context -> open(context.getSource(), errors, registry, modId)));
        }
        return oas.then(new OtherWord<>(known, RequiredArgumentBuilder.<S, String>argument(MOD, StringArgumentType.word())
            .executes(context -> open(context.getSource(), errors, registry, StringArgumentType.getString(context, MOD)))
            .build()));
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

    /** Any word but the known mods. Without this the game writes in its log that each mod name could be read in two ways. */
    private static final class OtherWord<S> extends ArgumentCommandNode<S, String> {
        private final List<String> known;

        OtherWord(List<String> known, ArgumentCommandNode<S, String> word) {
            super(word.getName(), word.getType(), word.getCommand(), word.getRequirement(), word.getRedirect(),
                word.getRedirectModifier(), word.isFork(), word.getCustomSuggestions());
            this.known = known;
        }

        @Override
        public boolean isValidInput(String input) {
            return !known.contains(input) && super.isValidInput(input);
        }
    }
}
