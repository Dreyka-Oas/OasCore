package oas.dreyka.oascore.client.sync;

import java.util.ArrayDeque;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import oas.dreyka.oascore.config.EditOutcome;
import oas.dreyka.oascore.config.sync.payload.EditResultPayload;
import oas.dreyka.oascore.config.sync.payload.EditRulePayload;
import oas.dreyka.oascore.config.watch.ListenerFailure;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class RemoteEditor implements SettingEditor {
    private static final Logger LOGGER = LoggerFactory.getLogger("OasCore");

    private final Consumer<EditRulePayload> sender;
    private final Map<String, Queue<Consumer<EditOutcome>>> waiting = new ConcurrentHashMap<>();
    private Object connection;

    public RemoteEditor(Consumer<EditRulePayload> sender) {
        this.sender = sender;
    }

    @Override
    public synchronized void submit(String modId, String key, String text, Consumer<EditOutcome> done) {
        if (connection == null) {
            throw new IllegalStateException("No server connection to send " + modId + "/" + key + " to");
        }
        sender.accept(new EditRulePayload(modId, key, text));
        waiting.compute(modId + "/" + key, (id, queue) -> {
            Queue<Consumer<EditOutcome>> kept = queue != null ? queue : new ArrayDeque<>();
            kept.add(done);
            return kept;
        });
    }

    public void complete(EditResultPayload result) {
        AtomicReference<Consumer<EditOutcome>> oldest = new AtomicReference<>();
        waiting.computeIfPresent(result.modId() + "/" + result.key(), (id, queue) -> {
            oldest.set(queue.poll());
            return queue.isEmpty() ? null : queue;
        });
        if (oldest.get() != null) {
            answer(oldest.get(), result);
        }
    }

    private static void answer(Consumer<EditOutcome> callback, EditResultPayload result) {
        try {
            callback.accept(result.outcome());
        } catch (Throwable e) {
            ListenerFailure.rethrowIfFatal(e);
            LOGGER.error("OasCore caught a failing edit callback of {} option {}", result.modId(), result.key(), e);
        }
    }

    public synchronized void connect(Object connection) {
        waiting.clear();
        this.connection = connection;
    }

    public synchronized void disconnect(Object connection) {
        if (this.connection != connection) {
            return;
        }
        waiting.clear();
        this.connection = null;
    }
}
