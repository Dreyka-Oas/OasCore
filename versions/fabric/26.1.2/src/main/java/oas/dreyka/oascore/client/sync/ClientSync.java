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
    private static final TickQueue TICKS = new TickQueue();
    private static final RemoteEditor EDITOR = new RemoteEditor(ClientPlayNetworking::send, TICKS);

    private ClientSync() {
    }

    public static void register(ConfigRegistry registry) {
        reloadComputerSettingsOnTicks(registry);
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
        ClientPlayConnectionEvents.INIT.register((handler, client) -> connect(EDITOR, rules, handler));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> disconnect(EDITOR, rules, handler));
        ClientTickEvents.END_CLIENT_TICK.register(client -> tick());
    }

    static void connect(RemoteEditor editor, RemoteRules rules, Object connection) {
        ReportedOnce.forget();
        editor.connect(connection);
        rules.connect(connection);
    }

    static void disconnect(RemoteEditor editor, RemoteRules rules, Object connection) {
        editor.disconnect(connection);
        rules.disconnect(connection);
    }

    static void reloadComputerSettingsOnTicks(ConfigRegistry registry) {
        registry.useExecutor(Side.DISPLAY, TICKS);
        registry.useExecutor(Side.LOCAL, TICKS);
    }

    static void tick() {
        TICKS.drain();
    }

    public static SettingEditor editor() {
        return EDITOR;
    }

    public static TickQueue ticks() {
        return TICKS;
    }
}
