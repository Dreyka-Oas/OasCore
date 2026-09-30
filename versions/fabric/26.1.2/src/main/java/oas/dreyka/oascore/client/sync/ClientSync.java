package oas.dreyka.oascore.client.sync;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.config.ConfigRegistry;
import oas.dreyka.oascore.config.sync.payload.EditResultPayload;
import oas.dreyka.oascore.config.sync.payload.RuleValuesPayload;
import oas.dreyka.oascore.config.sync.payload.RulesSchemaPayload;

public final class ClientSync {
    private static final RemoteEditor EDITOR = new RemoteEditor(ClientPlayNetworking::send);
    private static final TickQueue TICKS = new TickQueue();

    private ClientSync() {
    }

    public static void register(ConfigRegistry registry) {
        reloadDisplayOnTicks(registry);
        RemoteRules rules = new RemoteRules(registry, TICKS);
        ClientPlayNetworking.registerGlobalReceiver(RuleValuesPayload.TYPE, (payload, context) -> {
            if (!context.client().hasSingleplayerServer()) {
                rules.apply(context.player().connection, payload);
            }
        });
        ClientPlayNetworking.registerGlobalReceiver(RulesSchemaPayload.TYPE, (payload, context) -> {
            if (context.client().screen instanceof SchemaReceiver receiver) {
                receiver.acceptServerRules(payload);
            }
        });
        ClientPlayNetworking.registerGlobalReceiver(EditResultPayload.TYPE, (payload, context) -> EDITOR.complete(payload));
        ClientPlayConnectionEvents.INIT.register((handler, client) -> {
            EDITOR.connect(handler);
            rules.connect(handler);
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            EDITOR.disconnect(handler);
            rules.disconnect(handler);
        });
        ClientTickEvents.END_CLIENT_TICK.register(client -> tick());
    }

    static void reloadDisplayOnTicks(ConfigRegistry registry) {
        registry.useExecutor(Side.DISPLAY, TICKS);
    }

    static void tick() {
        TICKS.drain();
    }

    public static SettingEditor editor() {
        return EDITOR;
    }
}
