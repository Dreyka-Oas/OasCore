package oas.dreyka.oascore.config.sync;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Clock;
import java.util.List;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import oas.dreyka.oascore.config.ConfigRegistry;
import oas.dreyka.oascore.config.DemoSettings;
import oas.dreyka.oascore.config.TestTexts;
import oas.dreyka.oascore.config.sync.payload.EditResultPayload;
import oas.dreyka.oascore.config.sync.payload.EditRulePayload;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class RuleEditsTest {
    @TempDir
    Path folder;

    private ConfigRegistry registry;

    @BeforeAll
    static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @BeforeEach
    void registerDemo() {
        registry = new ConfigRegistry(folder, true, Clock.systemUTC(), TestTexts.NONE);
        new DemoSettings(registry.define("demo"));
        registry.register("demo");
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
}
