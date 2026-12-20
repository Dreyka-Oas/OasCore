package oas.dreyka.oascore.config.watch;

public final class ListenerFailure {
    private ListenerFailure() {
    }

    public static boolean endsTheProgram(Throwable failure) {
        return failure instanceof VirtualMachineError && !(failure instanceof StackOverflowError);
    }

    public static void rethrowIfFatal(Throwable failure) {
        if (endsTheProgram(failure)) {
            throw (VirtualMachineError) failure;
        }
    }
}
