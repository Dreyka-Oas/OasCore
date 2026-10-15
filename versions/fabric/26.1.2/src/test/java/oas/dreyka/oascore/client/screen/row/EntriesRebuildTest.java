package oas.dreyka.oascore.client.screen.row;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.input.KeyEvent;
import oas.dreyka.oascore.api.option.list.ListFlavour;
import oas.dreyka.oascore.client.screen.EnglishScreen;
import oas.dreyka.oascore.client.screen.model.ListEdit;
import oas.dreyka.oascore.client.screen.model.ScreenModel;
import oas.dreyka.oascore.client.screen.row.control.EntriesRow;
import oas.dreyka.oascore.client.screen.widget.popup.entries.EntriesPopup;
import oas.dreyka.oascore.client.sync.SettingEditor;
import oas.dreyka.oascore.config.EditOutcome;
import oas.dreyka.oascore.config.sync.payload.ModSchema;
import oas.dreyka.oascore.config.sync.payload.OptionSchema;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.lwjgl.glfw.GLFW;

class EntriesRebuildTest {
    private static final int CROSS_INSET = 7;
    private static final int SCREEN_HEIGHT = 480;
    private static final OptionSchema WORDS = new OptionSchema("bannedWords", "limits", "Limits", false,
        OptionSchema.Kind.LIST, "Banned words", "", "[\"creeper\"]", "[\"creeper\",\"skeleton\",\"zombie\"]", "", "", 16, List.of(), List.of(),
        Optional.of(ListFlavour.TEXT), Optional.empty(), 8);

    private final List<String> sent = new ArrayList<>();
    private final List<Consumer<EditOutcome>> waiting = new ArrayList<>();
    private final SettingEditor slowServer = (modId, key, text, done) -> {
        sent.add(text);
        waiting.add(done);
    };
    private final ScreenModel model = ScreenModel.local(List.of(new ModSchema("demo", "Demo", List.of(WORDS))), List.of(),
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

        assertEquals(List.of("zombie"), ListEdit.entries(sent.getLast()));
    }

    @Test
    void anAnswerArrivingAfterARebuildReachesTheNewRow() {
        remove(shownRow(), 1);
        EntriesRow rebuilt = shownRow();

        waiting.removeFirst().accept(EditOutcome.accepted("[\"creeper\",\"zombie\"]"));
        String summary = ((Button) rebuilt.children().getFirst()).getMessage().getString();
        remove(rebuilt, 0);

        assertEquals("creeper, zombie", summary);
        assertEquals(List.of("zombie"), ListEdit.entries(sent.getLast()));
    }

    private EntriesRow shownRow() {
        EntriesRow row = new EntriesRow(host, "demo", model.options("demo").getFirst());
        host.shown.clear();
        host.shown.add(row);
        return row;
    }

    private void remove(EntriesRow row, int line) {
        ((Button) row.children().getFirst()).onPress(new KeyEvent(GLFW.GLFW_KEY_ENTER, 0, 0));
        EntriesPopup panel = (EntriesPopup) host.popup.orElseThrow();
        panel.fit(SCREEN_HEIGHT);
        ScreenRectangle cross = panel.line(line);
        panel.mouseClicked(cross.right() - CROSS_INSET, cross.top() + cross.height() / 2.0);
    }
}
