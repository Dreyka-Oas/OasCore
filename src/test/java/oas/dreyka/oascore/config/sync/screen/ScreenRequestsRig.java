package oas.dreyka.oascore.config.sync.screen;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

/** A clock and a task queue the tests move by hand. */
abstract class ScreenRequestsRig {
    static final UUID ALEX = new UUID(0, 1);
    static final UUID STEVE = new UUID(0, 2);

    final AtomicLong now = new AtomicLong(5_000);
    final ScreenRequests requests = new ScreenRequests(now::get);
    final List<UUID> answers = new ArrayList<>();
    final List<Due> due = new ArrayList<>();

    record Due(Runnable task, long at) {
    }

    void ask(UUID player) {
        requests.request(player, () -> answers.add(player), (task, delay) -> due.add(new Due(task, now.get() + delay)));
    }

    void lag(long millis) {
        now.addAndGet(millis);
    }

    void pass(long millis) {
        now.addAndGet(millis);
        List<Due> ready = due.stream().filter(task -> task.at() <= now.get()).toList();
        due.removeAll(ready);
        ready.forEach(task -> task.task().run());
    }
}
