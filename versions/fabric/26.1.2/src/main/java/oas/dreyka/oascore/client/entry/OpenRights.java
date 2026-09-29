package oas.dreyka.oascore.client.entry;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.server.permissions.Permissions;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.config.ConfigRegistry;
import oas.dreyka.oascore.config.sync.payload.OpenScreenRequestPayload;

public final class OpenRights {
    private OpenRights() {
    }

    public static boolean canOpen(boolean inWorld, boolean hasDisplaySettings, boolean serverHasOasCore,
                                  boolean mayEdit) {
        return !inWorld || hasDisplaySettings || (serverHasOasCore && mayEdit);
    }

    public static boolean canOpen(Minecraft client, ConfigRegistry registry) {
        boolean inWorld = client.getConnection() != null;
        boolean display = registry.registered().stream().anyMatch(settings -> settings.hasSide(Side.DISPLAY));
        boolean serverHasOasCore = inWorld && ClientPlayNetworking.canSend(OpenScreenRequestPayload.TYPE);
        return canOpen(inWorld, display, serverHasOasCore, mayEdit(client));
    }

    private static boolean mayEdit(Minecraft client) {
        return client.hasSingleplayerServer()
            || (client.player != null && client.player.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER));
    }
}
