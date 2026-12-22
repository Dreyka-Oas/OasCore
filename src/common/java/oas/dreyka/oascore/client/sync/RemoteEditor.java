package oas.dreyka.oascore.client.sync;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import java.util.function.LongSupplier;
import oas.dreyka.oascore.api.option.Refusal;
import oas.dreyka.oascore.config.EditOutcome;
import oas.dreyka.oascore.config.sync.payload.EditResultPayload;
import oas.dreyka.oascore.config.sync.payload.EditRulePayload;
import oas.dreyka.oascore.config.watch.ListenerFailure;
import oas.dreyka.oascore.platform.SteadyClock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Sends an edit to the server and waits for its answer. */
public final class RemoteEditor implements SettingEditor {
    static final long LONGEST_WAIT_MILLIS = 10_000;
    private static final EditOutcome DROPPED = EditOutcome.refused("", Refusal.of(Refusal.Reason.TOO_FAST));
    private static final Logger LOGGER = LoggerFactory.getLogger("OasCore");

    private final Consumer<EditRulePayload> sender;
    private final Executor settler;
    private final LongSupplier millis;
    private final Map<String, Queue<Sent>> waiting = new ConcurrentHashMap<>();
    private Object connection;

    public RemoteEditor(Consumer<EditRulePayload> sender) {
        this(sender, Runnable::run);
    }

    public RemoteEditor(Consumer<EditRulePayload> sender, Executor settler) {
        this(sender, settler, SteadyClock::millis);
    }

    RemoteEditor(Consumer<EditRulePayload> sender, Executor settler, LongSupplier millis) {
        this.sender = sender;
        this.settler = settler;
        this.millis = millis;
    }

    @Override
    public synchronized void submit(String modId, String key, String text, Consumer<EditOutcome> done) {
        if (connection == null) {
            throw new IllegalStateException("No server connection to send " + modId + "/" + key + " to");
        }
        sender.accept(new EditRulePayload(modId, key, text));
        waiting.compute(modId + "/" + key, (id, queue) -> {
            Queue<Sent> kept = queue != null ? queue : new ArrayDeque<>();
            kept.add(new Sent(done, millis.getAsLong()));
            return kept;
        });
    }

    public void complete(EditResultPayload result) {
        AtomicReference<Sent> oldest = new AtomicReference<>();
        waiting.computeIfPresent(result.modId() + "/" + result.key(), (id, queue) -> {
            oldest.set(queue.poll());
            return queue.isEmpty() ? null : queue;
        });
        if (oldest.get() != null) {
            answer(oldest.get().done(), result.outcome(), result.modId() + "/" + result.key());
        }
    }

    /** A server drops the edits of a flood without an answer: past a while they are settled as refused. */
    public void settleUnanswered() {
        long now = millis.getAsLong();
        waiting.keySet().forEach(option -> {
            List<Sent> lost = new ArrayList<>();
            waiting.computeIfPresent(option, (id, queue) -> {
                while (!queue.isEmpty() && now - queue.peek().at() >= LONGEST_WAIT_MILLIS) {
                    lost.add(queue.poll());
                }
                return queue.isEmpty() ? null : queue;
            });
            lost.forEach(edit -> answer(edit.done(), DROPPED, option));
        });
    }

    private static void answer(Consumer<EditOutcome> callback, EditOutcome outcome, String option) {
        ListenerFailure.guarded(() -> callback.accept(outcome),
            e -> LOGGER.error("OasCore caught a failing edit callback of option {}", option, e));
    }

    public void connect(Object connection) {
        Map<String, Queue<Sent>> dropped;
        synchronized (this) {
            dropped = takeWaiting();
            this.connection = connection;
        }
        settleAsNotSent(dropped);
    }

    public void disconnect(Object connection) {
        Map<String, Queue<Sent>> dropped;
        synchronized (this) {
            if (this.connection != connection) {
                return;
            }
            dropped = takeWaiting();
            this.connection = null;
        }
        settleAsNotSent(dropped);
    }

    private Map<String, Queue<Sent>> takeWaiting() {
        Map<String, Queue<Sent>> taken = new LinkedHashMap<>();
        waiting.keySet().forEach(option -> waiting.computeIfPresent(option, (id, queue) -> {
            taken.put(id, queue);
            return null;
        }));
        return taken;
    }

    // The callbacks redraw a screen, which is unsafe while the game is tearing the connection down.
    private void settleAsNotSent(Map<String, Queue<Sent>> dropped) {
        if (!dropped.isEmpty()) {
            settler.execute(() -> dropped.forEach((option, edits) ->
                edits.forEach(edit -> answer(edit.done(), EditOutcome.NOT_SENT, option))));
        }
    }

    private record Sent(Consumer<EditOutcome> done, long at) {
    }
}
