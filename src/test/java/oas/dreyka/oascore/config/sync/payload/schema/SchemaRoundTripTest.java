package oas.dreyka.oascore.config.sync.payload.schema;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import oas.dreyka.oascore.api.option.FlagLine;
import oas.dreyka.oascore.api.option.list.IdKind;
import oas.dreyka.oascore.api.option.list.ListFlavour;
import oas.dreyka.oascore.config.fixture.settings.FlagSettings;
import oas.dreyka.oascore.config.fixture.settings.ListSettings;
import oas.dreyka.oascore.config.fixture.TestTexts;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.config.fixture.settings.DemoSettings;
import oas.dreyka.oascore.config.fixture.GameBoot;
import oas.dreyka.oascore.config.sync.SchemaBuilder;
import oas.dreyka.oascore.config.sync.payload.schema.ModSchema;
import oas.dreyka.oascore.config.sync.payload.schema.OptionSchema;
import oas.dreyka.oascore.config.sync.payload.schema.Release110SchemaReader;
import oas.dreyka.oascore.config.sync.payload.wire.WireTrips;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static oas.dreyka.oascore.config.sync.payload.schema.TestSchemas.option;

/** Checks that lists and flags cross the network, and that an older reader skips them. */
class SchemaRoundTripTest {
    @BeforeAll
    static void bootstrap() {
        GameBoot.start();
    }

    @Test
    void theLinesOfAFlagsOptionCrossTheWireWithTheirParentAndName() {
        ModSchema sent = SchemaBuilder.build(FlagSettings.standalone().settings, Side.RULES, TestTexts.NONE, "en_us");

        ModSchema received = WireTrips.roundTrip(ModSchema.CODEC, sent);

        assertEquals(sent, received);
        OptionSchema zombie = option(received, "rules/minecraft:zombie");
        assertEquals(new FlagLine("minecraft:zombie", "preset:monsters", "entity.minecraft.zombie", "mobs"), zombie.line().orElseThrow());
        assertEquals(List.of("natural", "spawner", "egg"), zombie.choices());
    }

    @Test
    void aListSchemaCrossesTheWireWithItsFlavourIdKindAndCap() {
        ModSchema sent = SchemaBuilder.build(ListSettings.standalone().settings, Side.RULES, TestTexts.NONE, "en_us");

        ModSchema received = WireTrips.roundTrip(ModSchema.CODEC, sent);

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
}
