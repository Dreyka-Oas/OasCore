package oas.dreyka.oascore.config.sync;

import io.netty.buffer.ByteBufUtil;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.config.ConfigRegistry;
import oas.dreyka.oascore.config.ModSettings;
import oas.dreyka.oascore.config.Setting;
import oas.dreyka.oascore.config.sync.payload.wire.WireLists;
import oas.dreyka.oascore.config.sync.payload.RuleValuesPayload;
import oas.dreyka.oascore.platform.ServerNetwork;

/** Sends the values of the rules to the players, split so each packet stays small enough. */
public final class RuleBroadcast {
    private RuleBroadcast() {
    }

    public static List<RuleValuesPayload> values(ModSettings settings) {
        List<RuleValuesPayload> payloads = new ArrayList<>();
        Map<String, String> values = new LinkedHashMap<>();
        int used = 0;
        for (Setting<?> setting : settings.settings(Side.RULES)) {
            String text = setting.currentText();
            int size = wireSize(setting.key()) + wireSize(text);
            if (!values.isEmpty() && used + size > SchemaBuilder.SCHEMA_BUDGET) {
                payloads.add(new RuleValuesPayload(settings.modId(), values));
                values = new LinkedHashMap<>();
                used = 0;
            }
            values.put(setting.key(), text);
            used += size;
        }
        payloads.add(new RuleValuesPayload(settings.modId(), values));
        return payloads;
    }

    private static int wireSize(String text) {
        int bytes = ByteBufUtil.utf8Bytes(text);
        return WireLists.countSize(bytes) + bytes;
    }

    public static void sendAll(MinecraftServer server, ModSettings settings) {
        List<RuleValuesPayload> payloads = values(settings);
        server.getPlayerList().getPlayers().forEach(player -> send(player, payloads));
    }

    public static void sendEverything(ServerPlayer player, ConfigRegistry registry) {
        registry.registered().stream()
            .filter(settings -> settings.hasSide(Side.RULES))
            .forEach(settings -> send(player, values(settings)));
    }

    private static void send(ServerPlayer player, List<RuleValuesPayload> payloads) {
        if (ServerNetwork.canSend(player, RuleValuesPayload.KIND)) {
            payloads.forEach(payload -> ServerNetwork.send(player, payload));
        }
    }
}
