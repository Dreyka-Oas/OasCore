package oas.dreyka.oascore.config.watch;

import java.util.concurrent.Executor;
import java.util.function.BooleanSupplier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public record ServerExecutor(Executor server, BooleanSupplier stopping) implements Executor {
    private static final Logger LOGGER = LoggerFactory.getLogger("OasCore");

    @Override
    public void execute(Runnable task) {
        if (stopping.getAsBoolean()) {
            LOGGER.debug("OasCore leaves a settings file change for the next start, the server is stopping");
            return;
        }
        server.execute(task);
    }
}
