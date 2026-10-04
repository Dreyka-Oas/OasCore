package oas.dreyka.oascore.config.sync.payload;

import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public final class Release110SchemaReader {
    private static final List<String> KNOWN_KINDS = List.of("BOOL", "INTEGER", "DECIMAL", "TEXT", "CHOICE");
    private static final StreamCodec<ByteBuf, List<String>> TEXTS = ByteBufCodecs.STRING_UTF8.apply(Payloads.list());

    private Release110SchemaReader() {
    }

    public static List<String> keptKeys(FriendlyByteBuf buffer) {
        buffer.readUtf();
        buffer.readUtf();
        int count = Payloads.readCount(buffer);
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
