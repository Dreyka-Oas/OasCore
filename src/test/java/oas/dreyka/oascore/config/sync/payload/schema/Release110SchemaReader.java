package oas.dreyka.oascore.config.sync.payload.schema;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.FriendlyByteBuf;
import oas.dreyka.oascore.config.sync.payload.wire.WireCodec;
import oas.dreyka.oascore.config.sync.payload.wire.WireLists;

/** Reads a description of settings the way release 1.1.0 does, to check that it still can. */
public final class Release110SchemaReader {
    private static final List<String> KNOWN_KINDS = List.of("BOOL", "INTEGER", "DECIMAL", "TEXT", "CHOICE");
    private static final WireCodec<List<String>> TEXTS = WireLists.texts();

    private Release110SchemaReader() {
    }

    public static List<String> keptKeys(FriendlyByteBuf buffer) {
        buffer.readUtf();
        buffer.readUtf();
        int count = WireLists.readCount(buffer);
        List<String> kept = new ArrayList<>();
        for (int index = 0; index < count; index++) {
            String key = buffer.readUtf();
            buffer.readUtf();
            buffer.readUtf();
            buffer.readBoolean();
            String kind = buffer.readUtf();
            for (int text = 0; text < 6; text++) {
                buffer.readUtf();
            }
            buffer.readVarInt();
            TEXTS.decode(buffer);
            TEXTS.decode(buffer);
            if (KNOWN_KINDS.contains(kind)) {
                kept.add(key);
            }
        }
        return kept;
    }
}
