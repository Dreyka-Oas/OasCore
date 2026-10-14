package oas.dreyka.oascore.config.sync.payload;

import static org.junit.jupiter.api.Assertions.assertEquals;

import io.netty.buffer.Unpooled;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.SharedConstants;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.Bootstrap;
import oas.dreyka.oascore.api.option.ListOption;
import oas.dreyka.oascore.api.option.list.ListFlavour;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class ListCapWireTest {
    private static final int CAP = ListOption.MOST_ENTRIES;
    private static final int STRUCTURE = 300;

    @BeforeAll
    static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test
    void schemasLongerThanTheLongestListCrossTheWire() {
        List<String> many = Collections.nCopies(STRUCTURE, "");
        List<OptionSchema> options = new ArrayList<>();
        Map<String, String> values = new LinkedHashMap<>();
        for (int index = 0; index < STRUCTURE; index++) {
            options.add(list("option" + index, CAP));
            values.put("option" + index, "[]");
        }
        OptionSchema choice = new OptionSchema("mode", "general", "General", false, OptionSchema.Kind.CHOICE,
            "Mode", "", "", "", "", "", 0, many, many);
        ModSchema wide = new ModSchema("demo", "Demo", options);
        ModSchema chosen = new ModSchema("demo", "Demo", List.of(choice));
        RulesSchemaPayload mods = new RulesSchemaPayload(true, Collections.nCopies(STRUCTURE, chosen));

        assertEquals(wide, roundTrip(ModSchema.CODEC, wide));
        assertEquals(chosen, roundTrip(ModSchema.CODEC, chosen));
        assertEquals(mods, roundTrip(RulesSchemaPayload.CODEC, mods));
        assertEquals(values, roundTrip(RuleValuesPayload.CODEC, new RuleValuesPayload("demo", values)).values());
    }

    @Test
    void aListAllowingMoreThanAnyOptionAcceptsIsDropped() {
        ModSchema schema = new ModSchema("demo", "Demo", List.of(list("past", CAP + 1), list("at", CAP)));

        assertEquals(List.of(list("at", CAP)), roundTrip(ModSchema.CODEC, schema).options());
    }

    private static OptionSchema list(String key, int maxEntries) {
        return new OptionSchema(key, "general", "General", false, OptionSchema.Kind.LIST, key, "", "[]", "[]", "", "",
            16, List.of(), List.of(), Optional.of(ListFlavour.TEXT), Optional.empty(), maxEntries);
    }

    private static <T> T roundTrip(StreamCodec<? super FriendlyByteBuf, T> codec, T value) {
        FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.buffer());
        codec.encode(buffer, value);
        return codec.decode(buffer);
    }
}
