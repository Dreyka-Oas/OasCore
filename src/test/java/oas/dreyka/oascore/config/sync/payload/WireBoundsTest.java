package oas.dreyka.oascore.config.sync.payload;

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
import net.minecraft.SharedConstants;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class WireBoundsTest {
    private static final int HUGE = Integer.MAX_VALUE;
    private static final int LONGEST_SENDABLE = 8192;

    @BeforeAll
    static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test
    void aHugeCountIsRefusedBeforeAnythingIsMade() {
        refused(ModSchema.CODEC, buffer -> choicesCounted(buffer, HUGE));
        refused(RuleValuesPayload.CODEC, buffer -> buffer.writeUtf("demo").writeVarInt(HUGE));
        refused(EditResultPayload.CODEC, buffer -> buffer.writeUtf("demo").writeUtf("key").writeUtf("")
            .writeUtf("TOO_LONG").writeVarInt(HUGE));
        refused(RulesSchemaPayload.CODEC, buffer -> {
            buffer.writeBoolean(true);
            buffer.writeVarInt(HUGE);
        });
        refused(ModSchema.CODEC, buffer -> buffer.writeUtf("demo").writeUtf("Demo").writeVarInt(HUGE));
    }

    @Test
    void aNegativeCountIsRefusedLikeAHugeOne() {
        refused(ModSchema.CODEC, buffer -> choicesCounted(buffer, -1));
        refused(RuleValuesPayload.CODEC, buffer -> buffer.writeUtf("demo").writeVarInt(-1));
        refused(EditResultPayload.CODEC, buffer -> buffer.writeUtf("demo").writeUtf("key").writeUtf("")
            .writeUtf("TOO_LONG").writeVarInt(-1));
        refused(RulesSchemaPayload.CODEC, buffer -> {
            buffer.writeBoolean(true);
            buffer.writeVarInt(-1);
        });
        refused(ModSchema.CODEC, buffer -> buffer.writeUtf("demo").writeUtf("Demo").writeVarInt(-1));
    }

    @Test
    void aCountJustAboveTheMaximumIsRefused() {
        refused(EditResultPayload.CODEC, buffer -> buffer.writeUtf("demo").writeUtf("key").writeUtf("")
            .writeUtf("TOO_LONG").writeVarInt(Payloads.MAX_ENTRIES + 1));
        refused(ModSchema.CODEC, buffer -> choicesCounted(buffer, Payloads.MAX_ENTRIES + 1));
    }

    @Test
    void listsAndMapsAtTheMaximumCrossTheWire() {
        List<String> many = Collections.nCopies(Payloads.MAX_ENTRIES, "");
        Map<String, String> values = new LinkedHashMap<>();
        for (int index = 0; index < Payloads.MAX_ENTRIES; index++) {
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

    private static <T> T roundTrip(WireCodec<T> codec, T value) {
        FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.buffer());
        codec.encode(buffer, value);
        return codec.decode(buffer);
    }
}
