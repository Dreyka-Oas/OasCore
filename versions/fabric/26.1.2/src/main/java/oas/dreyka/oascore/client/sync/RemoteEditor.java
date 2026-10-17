package oas.dreyka.oascore.client.sync;

import java.util.ArrayDeque;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;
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
    private final Executor settler;
    private final Map<String, Queue<Consumer<EditOutcome>>> waiting = new ConcurrentHashMap<>();
    private Object connection;

    public RemoteEditor(Consumer<EditRulePayload> sender) {
        this(sender, Runnable::run);
    }

    public RemoteEditor(Consumer<EditRulePayload> sender, Executor settler) {
        this.sender = sender;
        this.settler = settler;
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
            answer(oldest.get(), result.outcome(), result.modId() + "/" + result.key());
        }
    }

    private static void answer(Consumer<EditOutcome> callback, EditOutcome outcome, String option) {
        try {
            callback.accept(outcome);
        } catch (Throwable e) {
            ListenerFailure.rethrowIfFatal(e);
            LOGGER.error("OasCore caught a failing edit callback of option {}", option, e);
        }
    }

    public void connect(Object connection) {
        Map<String, Queue<Consumer<EditOutcome>>> dropped;
        synchronized (this) {
            dropped = takeWaiting();
            this.connection = connection;
        }
        settleAsNotSent(dropped);
    }

    public void disconnect(Object connection) {
        Map<String, Queue<Consumer<EditOutcome>>> dropped;
        synchronized (this) {
            if (this.connection != connection) {
                return;
            }
            dropped = takeWaiting();
            this.connection = null;
        }
        settleAsNotSent(dropped);
    }

    private Map<String, Queue<Consumer<EditOutcome>>> takeWaiting() {
        Map<String, Queue<Consumer<EditOutcome>>> taken = new LinkedHashMap<>();
        waiting.keySet().forEach(option -> waiting.computeIfPresent(option, (id, queue) -> {
            taken.put(id, queue);
            return null;
        }));
        return taken;
    }

    // The callbacks redraw a screen, which is unsafe while the game is tearing the connection down.
    private void settleAsNotSent(Map<String, Queue<Consumer<EditOutcome>>> dropped) {
        if (!dropped.isEmpty()) {
            settler.execute(() -> dropped.forEach((option, callbacks) ->
                callbacks.forEach(callback -> answer(callback, EditOutcome.NOT_SENT, option))));
        }
    }
}
