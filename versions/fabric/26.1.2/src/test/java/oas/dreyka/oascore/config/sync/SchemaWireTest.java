package oas.dreyka.oascore.config.sync;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.config.fixture.DemoSettings;
import oas.dreyka.oascore.config.ModTexts;
import oas.dreyka.oascore.config.sync.payload.ModSchema;
import oas.dreyka.oascore.config.sync.payload.OptionSchema;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class SchemaWireTest {
    private static final String LONG_TOOLTIP = "a" + "\uD840\uDC00".repeat(699);

    @BeforeAll
    static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test
    void theLocalScreenKeepsAModsLongTooltipWhole() {
        ModSchema local = SchemaBuilder.build(DemoSettings.standalone().settings, Side.RULES, longTooltip(), "en_us");

        assertEquals(LONG_TOOLTIP, tooltip(local));
    }

    @Test
    void theSchemaSentToAClientCutsALongTextOnAWholeCharacter() {
        ModSchema local = SchemaBuilder.build(DemoSettings.standalone().settings, Side.RULES, longTooltip(), "en_us");
        String sent = tooltip(SchemaBuilder.fit(List.of(local), mod -> {
        }).getFirst());

        assertEquals(SchemaBuilder.MAX_TEXT, sent.codePointCount(0, sent.length()));
        assertTrue(LONG_TOOLTIP.startsWith(sent));
        assertFalse(Character.isHighSurrogate(sent.charAt(sent.length() - 1)));
    }

    @Test
    void aModThatWouldPassTheBudgetIsLeftOutAndNamedOnce() {
        ModSchema small = SchemaBuilder.build(DemoSettings.standalone().settings, Side.RULES, longTooltip(), "en_us");
        List<String> leftOut = new ArrayList<>();

        List<ModSchema> kept = SchemaBuilder.fit(List.of(small, heavy("big"), heavy("last")), mod -> leftOut.add(mod.modId()));

        assertEquals(List.of("demo", "big"), kept.stream().map(ModSchema::modId).toList());
        assertEquals(List.of("last"), leftOut);
    }

    @Test
    void aModWhoseSchemaCannotBeEncodedIsLeftOutWithoutThrowing() {
        OptionSchema motd = new OptionSchema("motd", "general", "General", false, OptionSchema.Kind.TEXT, "Motd", "",
            "", "m".repeat(40_000), "", "", 100_000, List.of(), List.of());
        ModSchema small = SchemaBuilder.build(DemoSettings.standalone().settings, Side.RULES, longTooltip(), "en_us");
        List<String> leftOut = new ArrayList<>();

        List<ModSchema> kept = SchemaBuilder.fit(List.of(new ModSchema("motd", "Motd", List.of(motd)), small),
            mod -> leftOut.add(mod.modId()));

        assertEquals(List.of("demo"), kept.stream().map(ModSchema::modId).toList());
        assertEquals(List.of("motd"), leftOut);
    }

    private static ModSchema heavy(String modId) {
        String text = "x".repeat(30_000);
        List<OptionSchema> options = IntStream.range(0, SchemaBuilder.SCHEMA_BUDGET / 2 / text.length() + 1)
            .mapToObj(index -> new OptionSchema("key" + index, "general", "General", false, OptionSchema.Kind.TEXT,
                "Name", "", text, "", "", "", 32_767, List.of(), List.of()))
            .toList();
        return new ModSchema(modId, modId, options);
    }

    private static ModTexts longTooltip() {
        return new ModTexts() {
            @Override
            public String name(String modId) {
                return "Demo";
            }

            @Override
            public Map<String, String> lang(String modId, String languageCode) {
                return Map.of("demo.config.sleepDistance.tooltip", LONG_TOOLTIP);
            }
        };
    }

    private static String tooltip(ModSchema schema) {
        return schema.options().stream()
            .filter(option -> option.key().equals("sleepDistance"))
            .findFirst()
            .orElseThrow()
            .tooltip();
    }
}
