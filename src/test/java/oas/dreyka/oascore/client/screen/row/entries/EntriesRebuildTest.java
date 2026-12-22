package oas.dreyka.oascore.client.screen.row.entries;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.gui.components.Button;
import oas.dreyka.oascore.client.screen.EnglishScreen;
import oas.dreyka.oascore.client.screen.model.list.ListEdit;
import oas.dreyka.oascore.client.screen.model.ScreenModel;
import oas.dreyka.oascore.client.screen.row.TestHost;
import oas.dreyka.oascore.client.screen.row.control.EntriesRow;
import oas.dreyka.oascore.client.sync.SettingEditor;
import oas.dreyka.oascore.config.EditOutcome;
import oas.dreyka.oascore.config.sync.payload.schema.ModSchema;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** Checks a removed entry still waiting when the screen is rebuilt. */
class EntriesRebuildTest {

    private final List<String> sent = new ArrayList<>();
    private final List<Consumer<EditOutcome>> waiting = new ArrayList<>();
    private final SettingEditor slowServer = (modId, key, text, done) -> {
        sent.add(text);
        waiting.add(done);
    };
    private final ScreenModel model = ScreenModel.local(List.of(new ModSchema("demo", "Demo", List.of(EntriesClicks.WORDS))), List.of(),
        slowServer, slowServer);
    private final TestHost host = new TestHost(model);

    @BeforeAll
    static void bootstrap() {
        EnglishScreen.load();
    }

    @Test
    void anEntryRemovedAfterARebuildKeepsTheRemovalStillWaiting() {
        remove(shownRow(), 1);

        remove(shownRow(), 0);

        assertEquals(List.of("zombie"), ListEdit.entries(sent.get(sent.size() - 1)));
    }

    @Test
    void anAnswerArrivingAfterARebuildReachesTheNewRow() {
        remove(shownRow(), 1);
        EntriesRow rebuilt = shownRow();

        waiting.remove(0).accept(EditOutcome.accepted("[\"creeper\",\"spider\"]"));
        String summary = ((Button) rebuilt.widgets().get(0)).getMessage().getString();
        remove(rebuilt, 0);

        assertEquals("creeper, spider", summary);
        assertEquals(List.of("spider"), ListEdit.entries(sent.get(sent.size() - 1)));
    }

    private EntriesRow shownRow() {
        EntriesRow row = new EntriesRow(host, "demo", model.options("demo").get(0));
        host.shown.clear();
        host.shown.add(row);
        return row;
    }

    private void remove(EntriesRow row, int line) {
        EntriesClicks.clickCross(EntriesClicks.open(host, row), line);
    }
}
