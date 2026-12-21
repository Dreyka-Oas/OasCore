package oas.dreyka.oascore.config.io.write;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.WritableByteChannel;

/** Writes at most a few bytes per call, and can fail on every call after the first, like a disk that fills up. */
record SlowChannel(WritableByteChannel channel, boolean fullAfterFirstWrite) implements WritableByteChannel {
    private static final int BYTES_PER_WRITE = 3;

    static SlowChannel fewBytes(WritableByteChannel channel) {
        return new SlowChannel(channel, false);
    }

    static SlowChannel thenFull(WritableByteChannel channel) {
        return new SlowChannel(channel, true);
    }

    @Override
    public int write(ByteBuffer source) throws IOException {
        if (fullAfterFirstWrite && source.position() > 0) {
            throw new IOException("the disk is full");
        }
        int written = channel.write(source.slice(source.position(), Math.min(BYTES_PER_WRITE, source.remaining())));
        source.position(source.position() + written);
        return written;
    }

    @Override
    public boolean isOpen() {
        return channel.isOpen();
    }

    @Override
    public void close() {
    }
}
