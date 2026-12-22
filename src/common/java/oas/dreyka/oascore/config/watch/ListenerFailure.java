package oas.dreyka.oascore.config.watch;

import java.util.function.Consumer;

/** Decides which failures of a listener are reported and which must end the program. */
public final class ListenerFailure {
    private ListenerFailure() {
    }

    public static boolean endsTheProgram(Throwable failure) {
        return failure instanceof VirtualMachineError && !(failure instanceof StackOverflowError);
    }

    /** Runs a listener; a failure that does not end the program goes to the report instead of the caller. */
    public static void guarded(Runnable listener, Consumer<Throwable> report) {
        try {
            listener.run();
        } catch (Throwable e) {
            rethrowIfFatal(e);
            report.accept(e);
        }
    }

    public static void rethrowIfFatal(Throwable failure) {
        if (endsTheProgram(failure)) {
            throw (VirtualMachineError) failure;
        }
    }
}
