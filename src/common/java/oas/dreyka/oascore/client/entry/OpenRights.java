package oas.dreyka.oascore.client.entry;

import java.util.Optional;
import net.minecraft.client.Minecraft;
import oas.dreyka.oascore.client.platform.ClientNetwork;
import oas.dreyka.oascore.config.ConfigRegistry;
import oas.dreyka.oascore.config.ModSettings;
import oas.dreyka.oascore.config.sync.payload.OpenScreenRequestPayload;
import oas.dreyka.oascore.game.Players;

/** Who may open the settings screen, and what the others are told. */
public final class OpenRights {
    static final String OPERATORS_ONLY = "oascore.command.reserved";
    static final String NO_OASCORE = "oascore.command.no_oascore";

    private OpenRights() {
    }

    static Optional<String> refusal(boolean inWorld, boolean hasComputerSettings, boolean serverHasOasCore,
                                    boolean mayEdit) {
        if (!inWorld || hasComputerSettings || (serverHasOasCore && mayEdit)) {
            return Optional.empty();
        }
        return Optional.of(serverHasOasCore ? OPERATORS_ONLY : NO_OASCORE);
    }

    public static Optional<String> refusal(Minecraft client, ConfigRegistry registry) {
        boolean inWorld = client.getConnection() != null;
        boolean computer = registry.registered().stream().anyMatch(ModSettings::hasComputerSettings);
        boolean serverHasOasCore = inWorld && ClientNetwork.canSend(OpenScreenRequestPayload.KIND);
        return refusal(inWorld, computer, serverHasOasCore, mayEdit(client));
    }

    public static boolean canOpen(Minecraft client, ConfigRegistry registry) {
        return refusal(client, registry).isEmpty();
    }

    private static boolean mayEdit(Minecraft client) {
        return client.hasSingleplayerServer()
            || (client.player != null && Players.isOperator(client.player));
    }
}
