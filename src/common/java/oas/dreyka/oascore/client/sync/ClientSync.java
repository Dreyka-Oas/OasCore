package oas.dreyka.oascore.client.sync;

import net.minecraft.client.Minecraft;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.client.game.GameScreens;
import oas.dreyka.oascore.client.platform.ClientNetwork;
import oas.dreyka.oascore.client.screen.model.ScreenModel;
import oas.dreyka.oascore.config.ConfigRegistry;
import oas.dreyka.oascore.config.sync.payload.EditResultPayload;
import oas.dreyka.oascore.config.sync.payload.OasPacket;
import oas.dreyka.oascore.config.sync.payload.RuleValuesPayload;
import oas.dreyka.oascore.config.sync.payload.RulesSchemaPayload;

/** The client half: takes the rules of the server it plays on, sends edits, runs callbacks on ticks. */
public final class ClientSync {
    private static final TickQueue TICKS = new TickQueue();
    private static final RemoteEditor EDITOR = new RemoteEditor(ClientNetwork::send, TICKS);

    private final RemoteRules rules;

    public ClientSync(ConfigRegistry registry) {
        reloadComputerSettingsOnTicks(registry);
        rules = new RemoteRules(registry, TICKS);
    }

    public void connected(Object connection) {
        connect(EDITOR, rules, connection);
    }

    public void disconnected(Object connection) {
        disconnect(EDITOR, rules, connection);
    }

    public void receive(Object connection, OasPacket packet) {
        if (packet instanceof RuleValuesPayload values) {
            // In a world of this computer the rules are already here, the server reads the same files.
            if (!Minecraft.getInstance().hasSingleplayerServer()) {
                rules.apply(connection, values);
            }
        } else if (packet instanceof RulesSchemaPayload schema) {
            if (GameScreens.current() instanceof SchemaReceiver receiver) {
                receiver.acceptServerRules(schema);
            }
        } else if (packet instanceof EditResultPayload result) {
            EDITOR.complete(result);
        }
    }

    static void connect(RemoteEditor editor, RemoteRules rules, Object connection) {
        ScreenModel.forgetLeftOutOptions();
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

    public static void tick() {
        TICKS.drain();
        EDITOR.settleUnanswered();
    }

    public static SettingEditor editor() {
        return EDITOR;
    }

    public static TickQueue ticks() {
        return TICKS;
    }
}
