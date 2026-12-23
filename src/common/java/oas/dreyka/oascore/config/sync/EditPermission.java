package oas.dreyka.oascore.config.sync;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import oas.dreyka.oascore.config.ConfigRegistry;
import oas.dreyka.oascore.config.ModSettings;
import oas.dreyka.oascore.game.Players;

/** Who may change the rules of a server. */
public final class EditPermission {
    private EditPermission() {
    }

    /** The level a mod asks for, the default one when nobody registered it. */
    public static int level(ConfigRegistry registry, String modId) {
        return registry.find(modId).map(ModSettings::rulesLevel).orElse(ModSettings.DEFAULT_RULES_LEVEL);
    }

    public static boolean canEdit(MinecraftServer server, ServerPlayer player, int level) {
        return Players.ownsTheWorld(server, player) || Players.hasLevel(player, level);
    }
}
