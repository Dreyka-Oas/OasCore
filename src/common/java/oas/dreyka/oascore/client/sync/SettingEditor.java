package oas.dreyka.oascore.client.sync;

import java.util.function.Consumer;
import oas.dreyka.oascore.config.EditOutcome;

/** Where an edited value goes, and how the answer comes back. */
public interface SettingEditor {
    void submit(String modId, String key, String text, Consumer<EditOutcome> done);
}
