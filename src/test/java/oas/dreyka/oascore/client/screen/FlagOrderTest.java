package oas.dreyka.oascore.client.screen;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.config.fixture.settings.FlagSettings;
import oas.dreyka.oascore.config.fixture.settings.ListSettings;
import oas.dreyka.oascore.config.fixture.TestTexts;
import oas.dreyka.oascore.config.sync.SchemaBuilder;
import oas.dreyka.oascore.config.sync.payload.schema.OptionSchema;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static oas.dreyka.oascore.config.sync.payload.schema.TestSchemas.keys;

/** Checks the order of the lines of an option made of flags. */
class FlagOrderTest {
    @BeforeAll
    static void bootstrap() {
        EnglishScreen.load();
    }

    @Test
    void groupsKeepTheirOrderAndIdsFollowTheirNames() {
        assertEquals(List.of("rules/everything", "rules/preset:monsters", "rules/minecraft:allay", "rules/minecraft:zombie"),
            keys(FlagOrder.sorted("flags", SchemaBuilder.build(FlagSettings.standalone().settings, Side.RULES, TestTexts.NONE, "en_us").options())));
    }

    @Test
    void otherOptionsDoNotMove() {
        List<OptionSchema> options = SchemaBuilder.build(ListSettings.standalone().settings, Side.RULES, TestTexts.NONE, "en_us").options();

        assertEquals(keys(options), keys(FlagOrder.sorted("lists", options)));
    }
}
