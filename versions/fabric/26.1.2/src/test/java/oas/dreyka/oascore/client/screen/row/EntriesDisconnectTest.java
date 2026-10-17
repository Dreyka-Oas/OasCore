package oas.dreyka.oascore.client.screen.row;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Optional;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import oas.dreyka.oascore.api.option.list.ListFlavour;
import oas.dreyka.oascore.client.screen.EnglishScreen;
import oas.dreyka.oascore.client.screen.model.ScreenModel;
import oas.dreyka.oascore.client.screen.row.control.EntriesRow;
import oas.dreyka.oascore.client.screen.widget.popup.entries.EntriesPopup;
import oas.dreyka.oascore.client.sync.RemoteEditor;
import oas.dreyka.oascore.config.sync.payload.ModSchema;
import oas.dreyka.oascore.config.sync.payload.OptionSchema;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.lwjgl.glfw.GLFW;

class EntriesDisconnectTest {
    private static final int CROSS_INSET = 7;
    private static final int SCREEN_HEIGHT = 480;
    private static final List<String> CONFIRMED = List.of("creeper", "skeleton", "zombie");
    private static final OptionSchema WORDS = new OptionSchema("bannedWords", "limits", "Limits", false,
        OptionSchema.Kind.LIST, "Banned words", "", "[\"creeper\"]", "[\"creeper\",\"skeleton\",\"zombie\"]", "", "", 16,
        List.of(), List.of(), Optional.of(ListFlavour.TEXT), Optional.empty(), 8);

    private final Object connection = new Object();
    private final RemoteEditor server = new RemoteEditor(edit -> {
    });
    private final ScreenModel model = ScreenModel.local(List.of(new ModSchema("demo", "Demo", List.of(WORDS))), List.of(),
        server, server);
    private final TestHost host = new TestHost(model);

    @BeforeAll
    static void bootstrap() {
        EnglishScreen.load();
    }

    @Test
    void aRemovalWaitingWhenTheServerLeavesIsSettledAsNotSent() {
        server.connect(connection);
        EntriesPopup panel = open(shownRow());
        ScreenRectangle cross = panel.line(1);
        panel.mouseClicked(cross.right() - CROSS_INSET, cross.top() + cross.height() / 2.0);

        server.disconnect(connection);

        assertEquals(CONFIRMED, model.pending("demo", "bannedWords").shown(CONFIRMED));
        assertEquals(Optional.of("Demo, Banned words: not sent, the server connection is closed"),
            host.refusal.map(Component::getString));
    }

    private EntriesRow shownRow() {
        EntriesRow row = new EntriesRow(host, "demo", model.options("demo").getFirst());
        host.shown.add(row);
        return row;
    }

    private EntriesPopup open(EntriesRow row) {
        ((Button) row.children().getFirst()).onPress(new KeyEvent(GLFW.GLFW_KEY_ENTER, 0, 0));
        EntriesPopup panel = (EntriesPopup) host.popup.orElseThrow();
        panel.fit(SCREEN_HEIGHT);
        return panel;
    }
}
