package oas.dreyka.oascore.client.sync;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import oas.dreyka.oascore.config.EditOutcome;
import oas.dreyka.oascore.config.sync.payload.EditResultPayload;
import oas.dreyka.oascore.config.sync.payload.EditRulePayload;

public final class RemoteEditor implements SettingEditor {
    private final Consumer<EditRulePayload> sender;
    private final Map<String, Consumer<EditOutcome>> waiting = new ConcurrentHashMap<>();

    public RemoteEditor(Consumer<EditRulePayload> sender) {
        this.sender = sender;
    }

    @Override
    public void submit(String modId, String key, String text, Consumer<EditOutcome> done) {
        waiting.put(modId + "/" + key, done);
        sender.accept(new EditRulePayload(modId, key, text));
    }

    public void complete(EditResultPayload result) {
        Consumer<EditOutcome> done = waiting.remove(result.modId() + "/" + result.key());
        if (done != null) {
            done.accept(result.outcome());
        }
    }

    public void clear() {
        waiting.clear();
    }
}
