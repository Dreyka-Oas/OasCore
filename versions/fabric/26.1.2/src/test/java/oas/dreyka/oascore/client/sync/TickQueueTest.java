package oas.dreyka.oascore.client.sync;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.junit.jupiter.api.Test;

class TickQueueTest {
    @Test
    void aNoticeHandedOverByTheNetworkIsDeliveredOnceByTheNextDrain() throws InterruptedException {
        TickQueue queue = new TickQueue();
        List<Thread> heardOn = new CopyOnWriteArrayList<>();
        List<Runnable> minecraftTasks = new CopyOnWriteArrayList<>();

        Thread network = new Thread(() -> {
            minecraftTasks.add(() -> heardOn.add(Thread.currentThread()));
            queue.execute(() -> heardOn.add(Thread.currentThread()));
        });
        network.start();
        network.join();
        minecraftTasks.clear();
        assertTrue(heardOn.isEmpty());

        queue.drain();
        queue.drain();

        assertEquals(List.of(Thread.currentThread()), heardOn);
    }

    @Test
    void aTaskThatThrowsLeavesTheRestOfItsBatchToRun() {
        TickQueue queue = new TickQueue();
        List<String> ran = new ArrayList<>();

        queue.execute(() -> ran.add("first"));
        queue.execute(() -> {
            throw new IllegalStateException("broken task");
        });
        queue.execute(() -> ran.add("third"));
        queue.drain();

        assertEquals(List.of("first", "third"), ran);
    }
}
