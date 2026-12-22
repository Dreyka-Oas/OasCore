package oas.dreyka.oascore.client.screen;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import oas.dreyka.oascore.client.screen.model.ScreenModel;
import oas.dreyka.oascore.client.screen.row.TestHost;
import oas.dreyka.oascore.client.screen.row.control.ToggleRow;
import oas.dreyka.oascore.config.sync.payload.schema.OptionSchema;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** Which row of the settings list the keyboard is on. */
class OptionListTest {
    @BeforeAll
    static void bootstrap() {
        EnglishScreen.load();
    }

    @Test
    void noRowHasTheKeyboardWhenNothingIsFocused() {
        TestHost host = new TestHost(ScreenModel.awaitingServer(List.of(),
            (modId, key, text, done) -> { }, (modId, key, text, done) -> { }));
        OptionList list = new OptionList(host);
        list.place(0, 0, 400, 100);
        list.show(List.of(new ToggleRow(host, "demo", new OptionSchema("switch", "general", "General", false,
            OptionSchema.Kind.BOOL, "Switch", "", "true", "true", "", "", 0, List.of(), List.of()))));

        assertTrue(list.focusedRow().isEmpty());
    }
}
