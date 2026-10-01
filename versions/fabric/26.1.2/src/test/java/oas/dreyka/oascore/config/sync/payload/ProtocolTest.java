package oas.dreyka.oascore.config.sync.payload;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import oas.dreyka.oascore.api.option.Refusal;
import org.junit.jupiter.api.Test;

class ProtocolTest {
    private static final Map<Integer, List<String>> KINDS_BY_PROTOCOL = Map.of(
        1, List.of("BOOL", "INTEGER", "DECIMAL", "TEXT", "CHOICE"));
    private static final Map<Integer, List<String>> REASONS_BY_PROTOCOL = Map.of(
        1, List.of("OUT_OF_BOUNDS", "NOT_WHOLE_NUMBER", "NOT_A_NUMBER", "NOT_TRUE_OR_FALSE", "TOO_LONG",
            "UNKNOWN_CHOICE", "UNKNOWN_OPTION", "NOT_ALLOWED", "NOT_SAVED"));

    @Test
    void everyChannelCarriesTheProtocolNumber() {
        List<CustomPacketPayload.Type<?>> types = List.of(RuleValuesPayload.TYPE, RulesSchemaPayload.TYPE,
            EditResultPayload.TYPE, OpenScreenRequestPayload.TYPE, EditRulePayload.TYPE);

        assertEquals(List.of("rule_values", "rules_schema", "edit_result", "open_screen", "edit_rule").stream()
                .map(path -> "oascore:" + path + "_v" + Payloads.PROTOCOL).toList(),
            types.stream().map(type -> type.id().toString()).toList());
    }

    @Test
    void namesSentOnTheWireChangeOnlyWithTheProtocolNumber() {
        assertEquals(KINDS_BY_PROTOCOL.get(Payloads.PROTOCOL),
            Arrays.stream(OptionSchema.Kind.values()).map(Enum::name).toList(),
            "an option kind changed: raise Payloads.PROTOCOL and pin the new names here");
        assertEquals(REASONS_BY_PROTOCOL.get(Payloads.PROTOCOL),
            Arrays.stream(Refusal.Reason.values()).map(Enum::name).toList(),
            "a refusal reason changed: raise Payloads.PROTOCOL and pin the new names here");
    }
}
