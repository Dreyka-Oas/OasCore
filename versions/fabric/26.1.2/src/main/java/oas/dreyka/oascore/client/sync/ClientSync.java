package oas.dreyka.oascore.client.sync;

import java.util.concurrent.Executor;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import oas.dreyka.oascore.config.ConfigRegistry;
import oas.dreyka.oascore.config.sync.payload.EditResultPayload;
import oas.dreyka.oascore.config.sync.payload.RuleValuesPayload;
import oas.dreyka.oascore.config.sync.payload.RulesSchemaPayload;

public final class ClientSync {
    private static final RemoteEditor EDITOR = new RemoteEditor(ClientPlayNetworking::send);

    private ClientSync() {
    }

    public static void register(ConfigRegistry registry) {
        ClientPlayNetworking.registerGlobalReceiver(RuleValuesPayload.TYPE, (payload, context) -> {
            if (!context.client().hasSingleplayerServer()) {
                RemoteRules.apply(registry, payload);
            }
        });
        ClientPlayNetworking.registerGlobalReceiver(RulesSchemaPayload.TYPE, (payload, context) -> {
            if (context.client().screen instanceof SchemaReceiver receiver) {
                receiver.acceptServerRules(payload);
            }
        });
        ClientPlayNetworking.registerGlobalReceiver(EditResultPayload.TYPE, (payload, context) -> EDITOR.complete(payload));
        ClientPlayConnectionEvents.INIT.register((handler, client) -> forgetServer(registry, client));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> forgetServer(registry, client));
    }

    private static void forgetServer(ConfigRegistry registry, Executor listeners) {
        EDITOR.clear();
        RemoteRules.clear(registry, listeners);
    }

    public static SettingEditor editor() {
        return EDITOR;
    }
}
