package oas.dreyka.oascore.config.sync.payload;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.netty.buffer.Unpooled;
import io.netty.handler.codec.DecoderException;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.SharedConstants;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.Bootstrap;
import oas.dreyka.oascore.api.option.ListOption;
import oas.dreyka.oascore.api.option.list.ListFlavour;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class ListCapWireTest {
    private static final int CAP = ListOption.MOST_ENTRIES;

    @BeforeAll
    static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test
    void aCountPastTheLongestListIsRefusedBeforeAnyEntryIsRead() {
        FriendlyByteBuf choices = new FriendlyByteBuf(Unpooled.buffer());
        choices.writeUtf("demo").writeUtf("Demo").writeVarInt(1);
        choices.writeUtf("mode").writeUtf("general").writeUtf("General").writeBoolean(false).writeUtf("CHOICE");
        choices.writeUtf("Mode").writeUtf("").writeUtf("").writeUtf("").writeUtf("").writeUtf("").writeVarInt(0);
        choices.writeVarInt(CAP + 1);
        FriendlyByteBuf values = new FriendlyByteBuf(Unpooled.buffer());
        values.writeUtf("demo").writeVarInt(CAP + 1);

        assertThrows(DecoderException.class, () -> ModSchema.CODEC.decode(choices));
        assertThrows(DecoderException.class, () -> RuleValuesPayload.CODEC.decode(values));
    }

    @Test
    void aCountAtTheLongestListStillDecodes() {
        List<String> many = Collections.nCopies(CAP, "");
        Map<String, String> values = new LinkedHashMap<>();
        for (int index = 0; index < CAP; index++) {
            values.put(Integer.toString(index), "1");
        }
        OptionSchema choice = new OptionSchema("mode", "general", "General", false, OptionSchema.Kind.CHOICE,
            "Mode", "", "", "", "", "", 0, many, many);
        ModSchema schema = new ModSchema("demo", "Demo", List.of(choice));

        assertEquals(schema, roundTrip(schema));
        FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.buffer());
        RuleValuesPayload.CODEC.encode(buffer, new RuleValuesPayload("demo", values));
        assertEquals(values, RuleValuesPayload.CODEC.decode(buffer).values());
    }

    @Test
    void aListAllowingMoreThanAnyOptionAcceptsIsDropped() {
        ModSchema schema = new ModSchema("demo", "Demo", List.of(list("past", CAP + 1), list("at", CAP)));

        assertEquals(List.of(list("at", CAP)), roundTrip(schema).options());
    }

    private static OptionSchema list(String key, int maxEntries) {
        return new OptionSchema(key, "general", "General", false, OptionSchema.Kind.LIST, key, "", "[]", "[]", "", "",
            16, List.of(), List.of(), Optional.of(ListFlavour.TEXT), Optional.empty(), maxEntries);
    }

    private static ModSchema roundTrip(ModSchema schema) {
        FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.buffer());
        ModSchema.CODEC.encode(buffer, schema);
        return ModSchema.CODEC.decode(buffer);
    }
}
