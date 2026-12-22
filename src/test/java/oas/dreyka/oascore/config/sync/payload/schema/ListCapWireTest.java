package oas.dreyka.oascore.config.sync.payload.schema;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import oas.dreyka.oascore.api.option.ListOption;
import oas.dreyka.oascore.config.fixture.GameBoot;
import oas.dreyka.oascore.config.sync.payload.RuleValuesPayload;
import oas.dreyka.oascore.config.sync.payload.RulesSchemaPayload;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static oas.dreyka.oascore.config.sync.payload.wire.WireTrips.roundTrip;
import static oas.dreyka.oascore.config.sync.payload.schema.TestSchemas.textList;

/** Checks the longest list the network accepts. */
class ListCapWireTest {
    private static final int CAP = ListOption.MOST_ENTRIES;
    private static final int STRUCTURE = 300;

    @BeforeAll
    static void bootstrap() {
        GameBoot.start();
    }

    @Test
    void schemasLongerThanTheLongestListCrossTheWire() {
        List<String> many = Collections.nCopies(STRUCTURE, "");
        List<OptionSchema> options = new ArrayList<>();
        Map<String, String> values = new LinkedHashMap<>();
        for (int index = 0; index < STRUCTURE; index++) {
            options.add(textList("option" + index, CAP));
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
        ModSchema schema = new ModSchema("demo", "Demo", List.of(textList("past", CAP + 1), textList("at", CAP)));

        assertEquals(List.of(textList("at", CAP)), roundTrip(ModSchema.CODEC, schema).options());
    }
}
