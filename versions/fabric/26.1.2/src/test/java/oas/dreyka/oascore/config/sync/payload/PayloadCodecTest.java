package oas.dreyka.oascore.config.sync.payload;

import static org.junit.jupiter.api.Assertions.assertEquals;

import io.netty.buffer.Unpooled;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.SharedConstants;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.Bootstrap;
import oas.dreyka.oascore.api.option.Refusal;
import oas.dreyka.oascore.config.EditOutcome;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class PayloadCodecTest {
    @BeforeAll
    static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test
    void aSchemaCrossesTheWireUnchanged() {
        OptionSchema distance = new OptionSchema("sleepDistance", "general", "Général", false,
            OptionSchema.Kind.INTEGER, "Distance de sommeil", "À quelle distance un mob s'endort.", "48", "100",
            "8", "256", 0, List.of(), List.of());
        OptionSchema mode = new OptionSchema("sendMode", "general", "Général", false, OptionSchema.Kind.CHOICE,
            "Envoi", "", "grouped", "single", "", "", 0, List.of("grouped", "single"), List.of("Groupé", "Un par un"));
        RulesSchemaPayload sent = new RulesSchemaPayload(true, List.of(new ModSchema("demo", "Demo", List.of(distance, mode))));

        assertEquals(sent, roundTrip(RulesSchemaPayload.CODEC, sent));
    }

    @Test
    void ruleValuesKeepTheirDeclarationOrder() {
        Map<String, String> values = new LinkedHashMap<>();
        values.put("sleepDistance", "48");
        values.put("enabled", "true");
        values.put("wakeChance", "0.25");

        RuleValuesPayload received = roundTrip(RuleValuesPayload.CODEC, new RuleValuesPayload("demo", values));

        assertEquals(List.of("sleepDistance", "enabled", "wakeChance"), new ArrayList<>(received.values().keySet()));
    }

    @Test
    void aRefusalCrossesTheWireWithItsArguments() {
        EditOutcome refused = EditOutcome.refused("48", Refusal.of(Refusal.Reason.OUT_OF_BOUNDS, "8", "256"));

        EditResultPayload received = roundTrip(EditResultPayload.CODEC, EditResultPayload.of("demo", "sleepDistance", refused));

        assertEquals(refused, received.outcome());
    }

    @Test
    void anAcceptedEditCarriesNoReason() {
        EditResultPayload accepted = EditResultPayload.of("demo", "sleepDistance", EditOutcome.accepted("100"));

        assertEquals("", accepted.reason());
        assertEquals(EditOutcome.accepted("100"), roundTrip(EditResultPayload.CODEC, accepted).outcome());
    }

    @Test
    void aReasonThisClientDoesNotKnowReadsAsAnUnknownOption() {
        EditResultPayload fromNewerServer = new EditResultPayload("demo", "sleepDistance", "48", "SOMETHING_NEW", List.of());

        assertEquals(Refusal.Reason.UNKNOWN_OPTION, fromNewerServer.outcome().refusal().orElseThrow().reason());
    }

    @Test
    void anOptionOfAKindThisClientDoesNotKnowIsLeftOutOfItsMod() {
        OptionSchema enabled = new OptionSchema("enabled", "general", "General", false, OptionSchema.Kind.BOOL,
            "Enabled", "", "true", "true", "", "", 0, List.of(), List.of());
        OptionSchema mode = new OptionSchema("sendMode", "general", "General", false, OptionSchema.Kind.CHOICE,
            "Mode", "", "grouped", "single", "", "", 0, List.of("grouped", "single"), List.of("Grouped", "Single"));
        OptionSchema tag = new OptionSchema("nameTag", "limits", "Limits", false, OptionSchema.Kind.TEXT,
            "Name tag", "", "Sleepy", "Sleepy", "", "", 16, List.of(), List.of());
        FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.buffer());
        ModSchema.CODEC.encode(buffer, new ModSchema("demo", "Demo", List.of(enabled, mode, tag)));
        byte[] bytes = new byte[buffer.readableBytes()];
        buffer.readBytes(bytes);
        String wire = new String(bytes, StandardCharsets.ISO_8859_1).replace("CHOICE", "SLIDER");

        ModSchema received = ModSchema.CODEC.decode(new FriendlyByteBuf(Unpooled.wrappedBuffer(
            wire.getBytes(StandardCharsets.ISO_8859_1))));

        assertEquals(new ModSchema("demo", "Demo", List.of(enabled, tag)), received);
    }

    private static <T> T roundTrip(StreamCodec<? super FriendlyByteBuf, T> codec, T value) {
        FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.buffer());
        codec.encode(buffer, value);
        return codec.decode(buffer);
    }
}
