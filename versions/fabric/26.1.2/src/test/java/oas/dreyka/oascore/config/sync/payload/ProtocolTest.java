package oas.dreyka.oascore.config.sync.payload;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import oas.dreyka.oascore.api.option.Refusal;
import org.junit.jupiter.api.Test;

class ProtocolTest {
    private static final Map<Integer, List<String>> KINDS_BY_PROTOCOL = Map.of(
        1, List.of("BOOL", "INTEGER", "DECIMAL", "TEXT", "CHOICE", "LIST"));
    private static final Map<Integer, List<String>> REASONS_BY_PROTOCOL = Map.of(
        1, List.of("OUT_OF_BOUNDS", "NOT_WHOLE_NUMBER", "NOT_A_NUMBER", "NOT_TRUE_OR_FALSE", "TOO_LONG",
            "UNKNOWN_CHOICE", "UNKNOWN_OPTION", "NOT_ALLOWED", "NOT_SAVED", "DUPLICATE", "TOO_MANY", "NOT_A_LIST", "BAD_ID",
            "TOO_FAST", "BELOW_MINIMUM", "ABOVE_MAXIMUM"));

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
        assertNamesKept(KINDS_BY_PROTOCOL.get(Payloads.PROTOCOL), Arrays.stream(OptionSchema.Kind.values()).map(Enum::name).toList());
        assertNamesKept(REASONS_BY_PROTOCOL.get(Payloads.PROTOCOL), Arrays.stream(Refusal.Reason.values()).map(Enum::name).toList());
    }

    @Test
    void appendingANameIsCompatibleButRenamingOrRemovingOneIsNot() {
        List<String> pinned = List.of("BOOL", "TEXT");
        assertTrue(keepsPinnedNames(pinned, List.of("BOOL", "TEXT", "LIST")));
        assertFalse(keepsPinnedNames(pinned, List.of("BOOL", "WORDS")));
        assertFalse(keepsPinnedNames(pinned, List.of("BOOL")));
        assertFalse(keepsPinnedNames(pinned, List.of("TEXT", "BOOL")));
    }

    private static void assertNamesKept(List<String> pinned, List<String> current) {
        assertTrue(keepsPinnedNames(pinned, current),
            "adding a kind or a reason at the end is compatible; renaming or removing one needs PROTOCOL raised");
        assertEquals(pinned, current, "a name was appended: pin it here at the end of the current protocol");
    }

    private static boolean keepsPinnedNames(List<String> pinned, List<String> current) {
        return current.size() >= pinned.size() && current.subList(0, pinned.size()).equals(pinned);
    }
}
