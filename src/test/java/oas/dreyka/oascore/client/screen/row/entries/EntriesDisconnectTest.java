package oas.dreyka.oascore.client.screen.row.entries;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Optional;
import net.minecraft.network.chat.Component;
import oas.dreyka.oascore.client.screen.EnglishScreen;
import oas.dreyka.oascore.client.screen.model.ScreenModel;
import oas.dreyka.oascore.client.screen.row.TestHost;
import oas.dreyka.oascore.client.screen.row.control.EntriesRow;
import oas.dreyka.oascore.client.sync.RemoteEditor;
import oas.dreyka.oascore.config.sync.payload.schema.ModSchema;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** Checks a removed entry still waiting when the server leaves. */
class EntriesDisconnectTest {
    private static final List<String> CONFIRMED = List.of("creeper", "skeleton", "zombie");

    private final Object connection = new Object();
    private final RemoteEditor server = new RemoteEditor(edit -> {
    });
    private final ScreenModel model = ScreenModel.local(List.of(new ModSchema("demo", "Demo", List.of(EntriesClicks.WORDS))), List.of(),
        server, server);
    private final TestHost host = new TestHost(model);

    @BeforeAll
    static void bootstrap() {
        EnglishScreen.load();
    }

    @Test
    void aRemovalWaitingWhenTheServerLeavesIsSettledAsNotSent() {
        server.connect(connection);
        EntriesClicks.clickCross(EntriesClicks.open(host, shownRow()), 1);

        server.disconnect(connection);

        assertEquals(CONFIRMED, model.pending("demo", "bannedWords").shown(CONFIRMED));
        assertEquals(Optional.of("Demo, Banned words: not sent, the server connection is closed"),
            host.refusal.map(Component::getString));
    }

    private EntriesRow shownRow() {
        EntriesRow row = new EntriesRow(host, "demo", model.options("demo").get(0));
        host.shown.add(row);
        return row;
    }
}
