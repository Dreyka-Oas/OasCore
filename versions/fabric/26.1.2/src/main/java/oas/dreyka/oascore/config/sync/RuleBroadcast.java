package oas.dreyka.oascore.config.sync;

import java.util.LinkedHashMap;
import java.util.Map;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.config.ConfigRegistry;
import oas.dreyka.oascore.config.ModSettings;
import oas.dreyka.oascore.config.sync.payload.RuleValuesPayload;

public final class RuleBroadcast {
    private RuleBroadcast() {
    }

    public static RuleValuesPayload values(ModSettings settings) {
        Map<String, String> values = new LinkedHashMap<>();
        settings.settings(Side.RULES).forEach(setting -> values.put(setting.key(), setting.currentText()));
        return new RuleValuesPayload(settings.modId(), values);
    }

    public static void sendAll(MinecraftServer server, ModSettings settings) {
        RuleValuesPayload payload = values(settings);
        server.getPlayerList().getPlayers().forEach(player -> send(player, payload));
    }

    public static void sendEverything(ServerPlayer player, ConfigRegistry registry) {
        registry.registered().stream()
            .filter(settings -> settings.hasSide(Side.RULES))
            .forEach(settings -> send(player, values(settings)));
    }

    private static void send(ServerPlayer player, RuleValuesPayload payload) {
        if (ServerPlayNetworking.canSend(player, RuleValuesPayload.TYPE)) {
            ServerPlayNetworking.send(player, payload);
        }
    }
}
