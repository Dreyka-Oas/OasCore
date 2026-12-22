package oas.dreyka.oascore.config.sync;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Clock;
import java.util.List;
import java.util.Optional;
import oas.dreyka.oascore.api.option.Refusal;
import oas.dreyka.oascore.config.EditOutcome;
import oas.dreyka.oascore.config.ConfigRegistry;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.config.fixture.settings.DemoSettings;
import oas.dreyka.oascore.config.fixture.GameBoot;
import oas.dreyka.oascore.config.fixture.settings.ListSettings;
import oas.dreyka.oascore.config.fixture.settings.MachineSettings;
import oas.dreyka.oascore.config.fixture.TestTexts;
import oas.dreyka.oascore.config.sync.payload.EditResultPayload;
import oas.dreyka.oascore.config.sync.payload.EditRulePayload;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Checks how the server treats the edits of the players. */
class RuleEditsTest {
    @TempDir
    Path folder;

    private ConfigRegistry registry;
    private MachineSettings machine;
    private ListSettings lists;

    @BeforeAll
    static void bootstrap() {
        GameBoot.start();
    }

    @BeforeEach
    void registerDemo() {
        registry = new ConfigRegistry(folder, true, Clock.systemUTC(), TestTexts.NONE);
        new DemoSettings(registry.define("demo"));
        registry.register("demo");
        machine = new MachineSettings(registry.define("machine"));
        registry.register("machine");
        lists = new ListSettings(registry.define("lists"));
        registry.register("lists");
    }

    @AfterEach
    void closeRegistry() throws IOException {
        registry.close();
    }

    @Test
    void aPlayerWithoutRightsGetsBackTheValueOfARuleOnly() {
        EditResultPayload rule = RuleEdits.refusedWithoutRights(new EditRulePayload("demo", "sleepDistance", "100"), registry);
        EditResultPayload display = RuleEdits.refusedWithoutRights(new EditRulePayload("demo", "showParticles", "false"), registry);

        assertEquals(List.of("NOT_ALLOWED", "48"), List.of(rule.reason(), rule.currentText()));
        assertEquals(List.of("NOT_ALLOWED", ""), List.of(display.reason(), display.currentText()));
    }

    @Test
    void anUnknownModOrKeyComesBackCut() {
        String longName = "k".repeat(30_000);

        EditResultPayload unknownKey = RuleEdits.refusedWithoutRights(new EditRulePayload("demo", longName, "1"), registry);
        EditResultPayload unknownMod = RuleEdits.refusedWithoutRights(new EditRulePayload(longName, longName, "1"), registry);

        assertEquals(List.of("demo", "k".repeat(64)), List.of(unknownKey.modId(), unknownKey.key()));
        assertEquals(List.of("k".repeat(64), "k".repeat(64)), List.of(unknownMod.modId(), unknownMod.key()));
        assertEquals("", unknownMod.currentText());
    }

    @Test
    void theLogNamesWhoChangedARuleOnlyWhenItChanged() {
        EditRulePayload edit = new EditRulePayload("demo", "sleepDistance", "100");

        assertEquals(Optional.of("Alex set demo sleepDistance to 100"),
            RuleEdits.changeLine("Alex", edit, "48", EditOutcome.accepted("100")));
        assertEquals(Optional.empty(), RuleEdits.changeLine("Alex", edit, "100", EditOutcome.accepted("100")));
        assertEquals(Optional.empty(), RuleEdits.changeLine("Alex", edit, "48",
            EditOutcome.refused("48", Refusal.of(Refusal.Reason.OUT_OF_BOUNDS, "8", "256"))));
    }

    @Test
    void aTextValueCannotAddALineToTheLog() {
        EditRulePayload edit = new EditRulePayload("demo", "nameTag", "a\nb");

        assertEquals(Optional.of("Alex set demo nameTag to a\\u000ab"),
            RuleEdits.changeLine("Alex", edit, "Sleepy", EditOutcome.accepted("a\nb")));
    }

    @Test
    void anOperatorSetsAListRuleAndAPlayerWithoutRightsGetsTheListBack() {
        EditRulePayload edit = new EditRulePayload("lists", "bannedWords", "[\"creeper\",\"ghast\"]");

        EditResultPayload player = RuleEdits.refusedWithoutRights(edit, registry);
        EditOutcome operator = registry.edit("lists", "bannedWords", edit.text(), Side.RULES);

        assertEquals(List.of("NOT_ALLOWED", "[\"creeper\"]"), List.of(player.reason(), player.currentText()));
        assertEquals(EditOutcome.accepted("[\"creeper\",\"ghast\"]"), operator);
        assertEquals(List.of("creeper", "ghast"), lists.bannedWords.get());
        assertEquals(Optional.of("Alex set lists bannedWords to [\"creeper\",\"ghast\"]"),
            RuleEdits.changeLine("Alex", edit, "[\"creeper\"]", operator));
    }

    @Test
    void anOperatorListWithADuplicateIsRefusedAndChangesNothing() {
        EditOutcome outcome = registry.edit("lists", "bannedWords", "[\"a\",\"a\"]", Side.RULES);

        assertEquals(EditOutcome.refused("[\"creeper\"]", Refusal.of(Refusal.Reason.DUPLICATE, "a")), outcome);
        assertEquals(List.of("creeper"), lists.bannedWords.get());
    }

    @Test
    void aValueAppliedButNotSavedIsLoggedWithWhoSetIt() {
        EditRulePayload edit = new EditRulePayload("demo", "sleepDistance", "100");

        assertEquals(Optional.of("Alex set demo sleepDistance to 100, not saved, the settings file could not be written"),
            RuleEdits.changeLine("Alex", edit, "48", EditOutcome.refused("100", Refusal.of(Refusal.Reason.NOT_SAVED))));
    }

    @Test
    void aRuleEditNamingALocalSettingIsRefusedAndChangesNothing() {
        EditRulePayload edit = new EditRulePayload("machine", "cpuThreads", "40");

        EditResultPayload operator = EditResultPayload.of("machine", "cpuThreads",
            registry.edit("machine", "cpuThreads", "40", Side.RULES));
        EditResultPayload player = RuleEdits.refusedWithoutRights(edit, registry);

        assertEquals(List.of("UNKNOWN_OPTION", "NOT_ALLOWED"), List.of(operator.reason(), player.reason()));
        assertEquals(List.of("", ""), List.of(operator.currentText(), player.currentText()));
        assertEquals(2, machine.cpuThreads.get());
    }
}
