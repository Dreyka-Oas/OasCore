package oas.dreyka.oascore.config.sync;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.IntStream;
import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import oas.dreyka.oascore.api.option.FlagLine;
import oas.dreyka.oascore.api.option.list.IdKind;
import oas.dreyka.oascore.api.option.list.ListFlavour;
import oas.dreyka.oascore.config.fixture.FlagSettings;
import oas.dreyka.oascore.config.fixture.ListSettings;
import oas.dreyka.oascore.config.fixture.TestTexts;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.config.ModTexts;
import oas.dreyka.oascore.config.fixture.DemoSettings;
import oas.dreyka.oascore.config.sync.payload.ModSchema;
import oas.dreyka.oascore.config.sync.payload.OptionSchema;
import oas.dreyka.oascore.config.sync.payload.Release110SchemaReader;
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
        }).get(0));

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

    @Test
    void theLinesOfAFlagsOptionCrossTheWireWithTheirParentAndName() {
        ModSchema sent = SchemaBuilder.build(FlagSettings.standalone().settings, Side.RULES, TestTexts.NONE, "en_us");

        ModSchema received = roundTrip(sent);

        assertEquals(sent, received);
        OptionSchema zombie = option(received, "rules/minecraft:zombie");
        assertEquals(new FlagLine("minecraft:zombie", "preset:monsters", "entity.minecraft.zombie", "mobs"), zombie.line().orElseThrow());
        assertEquals(List.of("natural", "spawner", "egg"), zombie.choices());
    }

    @Test
    void aListSchemaCrossesTheWireWithItsFlavourIdKindAndCap() {
        ModSchema sent = SchemaBuilder.build(ListSettings.standalone().settings, Side.RULES, TestTexts.NONE, "en_us");

        ModSchema received = roundTrip(sent);

        assertEquals(sent, received);
        OptionSchema blocks = option(received, "blocks");
        assertEquals(List.of(OptionSchema.Kind.LIST, Optional.of(ListFlavour.ID), Optional.of(IdKind.BLOCK), 8, "[\"minecraft:stone\"]"),
            List.of(blocks.kind(), blocks.listFlavour(), blocks.idKind(), blocks.maxEntries(), blocks.currentText()));
        OptionSchema heights = option(received, "heights");
        assertEquals(List.of(Optional.of(ListFlavour.INTEGER), Optional.empty(), 64, "0", "320", "[64]"),
            List.of(heights.listFlavour(), heights.idKind(), heights.maxEntries(), heights.min(), heights.max(), heights.currentText()));
        OptionSchema words = option(received, "bannedWords");
        assertEquals(List.of(Optional.of(ListFlavour.TEXT), 16, List.of()), List.of(words.listFlavour(), words.maxLength(), words.choices()));
    }

    @Test
    void aReaderFromBeforeListsAndFlagsSkipsThemAndReadsTheRest() {
        ModSchema demo = SchemaBuilder.build(DemoSettings.standalone().settings, Side.RULES, TestTexts.NONE, "en_us");
        ModSchema lists = SchemaBuilder.build(ListSettings.standalone().settings, Side.RULES, TestTexts.NONE, "en_us");
        List<OptionSchema> mixed = new ArrayList<>(lists.options());
        mixed.addAll(1, demo.options());
        mixed.addAll(2, SchemaBuilder.build(FlagSettings.standalone().settings, Side.RULES, TestTexts.NONE, "en_us").options());
        FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.buffer());
        ModSchema.CODEC.encode(buffer, new ModSchema("mixed", "Mixed", mixed));

        List<String> kept = Release110SchemaReader.keptKeys(buffer);

        assertEquals(demo.options().stream().map(OptionSchema::key).toList(), kept);
        assertEquals(0, buffer.readableBytes());
    }

    private static ModSchema roundTrip(ModSchema schema) {
        FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.buffer());
        ModSchema.CODEC.encode(buffer, schema);
        return ModSchema.CODEC.decode(buffer);
    }

    private static OptionSchema option(ModSchema schema, String key) {
        return schema.options().stream().filter(option -> option.key().equals(key)).findFirst().orElseThrow();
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
