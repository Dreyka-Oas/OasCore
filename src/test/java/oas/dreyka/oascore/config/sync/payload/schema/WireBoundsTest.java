package oas.dreyka.oascore.config.sync.payload.schema;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.netty.buffer.Unpooled;
import io.netty.handler.codec.DecoderException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import oas.dreyka.oascore.api.option.list.ListFlavour;
import java.util.function.Consumer;
import net.minecraft.network.FriendlyByteBuf;
import oas.dreyka.oascore.config.fixture.GameBoot;
import oas.dreyka.oascore.config.sync.payload.EditResultPayload;
import oas.dreyka.oascore.config.sync.payload.RuleValuesPayload;
import oas.dreyka.oascore.config.sync.payload.RulesSchemaPayload;
import oas.dreyka.oascore.config.sync.payload.wire.WireCodec;
import oas.dreyka.oascore.config.sync.payload.wire.WireLists;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static oas.dreyka.oascore.config.sync.payload.wire.WireTrips.roundTrip;

/** Checks that a wrong count is refused before any memory is taken for it. */
class WireBoundsTest {
    private static final int HUGE = Integer.MAX_VALUE;
    private static final int LONGEST_SENDABLE = 8192;

    @BeforeAll
    static void bootstrap() {
        GameBoot.start();
    }

    @ParameterizedTest
    @ValueSource(ints = {HUGE, -1})
    void aHugeOrNegativeCountIsRefusedBeforeAnythingIsMade(int count) {
        refused(ModSchema.CODEC, buffer -> choicesCounted(buffer, count));
        refused(RuleValuesPayload.CODEC, buffer -> buffer.writeUtf("demo").writeVarInt(count));
        refused(EditResultPayload.CODEC, buffer -> buffer.writeUtf("demo").writeUtf("key").writeUtf("")
            .writeUtf("TOO_LONG").writeVarInt(count));
        refused(RulesSchemaPayload.CODEC, buffer -> {
            buffer.writeBoolean(true);
            buffer.writeVarInt(count);
        });
        refused(ModSchema.CODEC, buffer -> buffer.writeUtf("demo").writeUtf("Demo").writeVarInt(count));
    }

    @Test
    void aCountJustAboveTheMaximumIsRefused() {
        refused(EditResultPayload.CODEC, buffer -> buffer.writeUtf("demo").writeUtf("key").writeUtf("")
            .writeUtf("TOO_LONG").writeVarInt(WireLists.MAX_ENTRIES + 1));
        refused(ModSchema.CODEC, buffer -> choicesCounted(buffer, WireLists.MAX_ENTRIES + 1));
    }

    @Test
    void listsAndMapsAtTheMaximumCrossTheWire() {
        List<String> many = Collections.nCopies(WireLists.MAX_ENTRIES, "");
        Map<String, String> values = new LinkedHashMap<>();
        for (int index = 0; index < WireLists.MAX_ENTRIES; index++) {
            values.put(Integer.toString(index), "1");
        }
        EditResultPayload arguments = new EditResultPayload("demo", "key", "", "TOO_LONG", many);
        OptionSchema choice = new OptionSchema("mode", "general", "General", false, OptionSchema.Kind.CHOICE,
            "Mode", "", "", "", "", "", 0, many, many);
        ModSchema schema = new ModSchema("demo", "Demo", List.of(choice));

        assertEquals(arguments, roundTrip(EditResultPayload.CODEC, arguments));
        assertEquals(values, roundTrip(RuleValuesPayload.CODEC, new RuleValuesPayload("demo", values)).values());
        assertEquals(schema, roundTrip(ModSchema.CODEC, schema));
    }

    @Test
    void aListAtTheLongestSendableTextCrossesTheWire() {
        List<String> entries = new ArrayList<>(Collections.nCopies(31, "\"" + "w".repeat(254) + "\""));
        entries.add("\"" + "w".repeat(221) + "\"");
        String text = "[" + String.join(",", entries) + "]";
        OptionSchema list = new OptionSchema("words", "general", "General", false, OptionSchema.Kind.LIST, "Words", "", "[]",
            text, "", "", 256, List.of(), List.of(), Optional.of(ListFlavour.TEXT), Optional.empty(), 256,
            Optional.empty());
        ModSchema schema = new ModSchema("demo", "Demo", List.of(list));

        assertEquals(LONGEST_SENDABLE, text.length());
        assertEquals(schema, roundTrip(ModSchema.CODEC, schema));
        assertEquals(Map.of("words", text), roundTrip(RuleValuesPayload.CODEC, new RuleValuesPayload("demo", Map.of("words", text))).values());
    }

    private static void choicesCounted(FriendlyByteBuf buffer, int count) {
        buffer.writeUtf("demo").writeUtf("Demo").writeVarInt(1);
        buffer.writeUtf("mode").writeUtf("general").writeUtf("General");
        buffer.writeBoolean(false);
        buffer.writeUtf("CHOICE");
        buffer.writeUtf("Mode").writeUtf("").writeUtf("").writeUtf("").writeUtf("").writeUtf("").writeVarInt(0);
        buffer.writeVarInt(count);
    }

    private static void refused(WireCodec<?> codec, Consumer<FriendlyByteBuf> written) {
        FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.buffer());
        written.accept(buffer);
        assertThrows(DecoderException.class, () -> codec.decode(buffer));
    }
}
