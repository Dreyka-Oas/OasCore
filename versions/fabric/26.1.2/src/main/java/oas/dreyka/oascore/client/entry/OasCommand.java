package oas.dreyka.oascore.client.entry;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import java.util.List;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import oas.dreyka.oascore.client.screen.ConfigScreen;
import oas.dreyka.oascore.config.ConfigRegistry;
import oas.dreyka.oascore.config.ModSettings;

public final class OasCommand {
    private static final String MOD = "mod";

    private OasCommand() {
    }

    public static void register(ConfigRegistry registry) {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, buildContext) -> register(dispatcher, registry));
    }

    private static void register(CommandDispatcher<FabricClientCommandSource> dispatcher, ConfigRegistry registry) {
        dispatcher.register(ClientCommands.literal("oas")
            .executes(context -> open(context.getSource(), registry, ""))
            .then(ClientCommands.argument(MOD, StringArgumentType.word())
                .suggests((context, builder) -> SharedSuggestionProvider.suggest(modIds(registry), builder))
                .executes(context -> open(context.getSource(), registry, StringArgumentType.getString(context, MOD)))));
    }

    private static int open(FabricClientCommandSource source, ConfigRegistry registry, String modId) {
        if (!modId.isEmpty() && !modIds(registry).contains(modId)) {
            source.sendError(Component.translatable("oascore.command.unknown_mod", modId));
            return 0;
        }
        if (!OpenRights.canOpen(source.getClient(), registry)) {
            source.sendError(Component.translatable("oascore.command.reserved"));
            return 0;
        }
        source.getClient().schedule(() -> source.getClient().setScreen(new ConfigScreen(null, modId)));
        return 1;
    }

    private static List<String> modIds(ConfigRegistry registry) {
        return registry.registered().stream().map(ModSettings::modId).toList();
    }
}
