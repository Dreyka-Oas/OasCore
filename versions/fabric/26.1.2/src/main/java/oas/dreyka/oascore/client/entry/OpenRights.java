package oas.dreyka.oascore.client.entry;

import java.util.Optional;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.server.permissions.Permissions;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.config.ConfigRegistry;
import oas.dreyka.oascore.config.sync.payload.OpenScreenRequestPayload;

public final class OpenRights {
    static final String OPERATORS_ONLY = "oascore.command.reserved";
    static final String NO_OASCORE = "oascore.command.no_oascore";

    private OpenRights() {
    }

    static Optional<String> refusal(boolean inWorld, boolean hasDisplaySettings, boolean serverHasOasCore,
                                    boolean mayEdit) {
        if (!inWorld || hasDisplaySettings || (serverHasOasCore && mayEdit)) {
            return Optional.empty();
        }
        return Optional.of(serverHasOasCore ? OPERATORS_ONLY : NO_OASCORE);
    }

    public static Optional<String> refusal(Minecraft client, ConfigRegistry registry) {
        boolean inWorld = client.getConnection() != null;
        boolean display = registry.registered().stream().anyMatch(settings -> settings.hasSide(Side.DISPLAY) || settings.hasSide(Side.LOCAL));
        boolean serverHasOasCore = inWorld && ClientPlayNetworking.canSend(OpenScreenRequestPayload.TYPE);
        return refusal(inWorld, display, serverHasOasCore, mayEdit(client));
    }

    public static boolean canOpen(Minecraft client, ConfigRegistry registry) {
        return refusal(client, registry).isEmpty();
    }

    private static boolean mayEdit(Minecraft client) {
        return client.hasSingleplayerServer()
            || (client.player != null && client.player.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER));
    }
}
