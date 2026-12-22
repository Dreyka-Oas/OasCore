package oas.dreyka.oascore.config.sync;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.netty.buffer.Unpooled;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.network.FriendlyByteBuf;
import oas.dreyka.oascore.api.OptionGroup;
import oas.dreyka.oascore.api.TestOptions;
import oas.dreyka.oascore.config.fixture.settings.ListSettings;
import oas.dreyka.oascore.config.ModSettings;
import oas.dreyka.oascore.config.fixture.GameBoot;
import oas.dreyka.oascore.config.sync.payload.RuleValuesPayload;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static oas.dreyka.oascore.config.fixture.TestLetters.HEAVY_TEXT;

/** Checks how the values of the rules are split into packets. */
class RuleBroadcastTest {
    @BeforeAll
    static void bootstrap() {
        GameBoot.start();
    }

    @Test
    void valuesPastOnePacketsBudgetArriveWholeInSeveralPayloads() {
        ModSettings settings = new ModSettings("heavy");
        OptionGroup general = TestOptions.wrap(settings).rules("general");
        Map<String, String> declared = new LinkedHashMap<>();
        for (int index = 0; index < 60; index++) {
            general.text("motd" + index, HEAVY_TEXT, HEAVY_TEXT.length());
            declared.put("motd" + index, HEAVY_TEXT);
        }
        Map<String, String> received = new LinkedHashMap<>();

        List<RuleValuesPayload> sent = RuleBroadcast.values(settings);
        for (RuleValuesPayload payload : sent) {
            FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.buffer());
            RuleValuesPayload.CODEC.encode(buffer, payload);
            assertTrue(buffer.readableBytes() <= SchemaBuilder.SCHEMA_BUDGET, buffer.readableBytes() + " bytes");
            RuleValuesPayload decoded = RuleValuesPayload.CODEC.decode(buffer);
            assertEquals("heavy", decoded.modId());
            received.putAll(decoded.values());
        }

        assertTrue(sent.size() > 1);
        assertEquals(declared, received);
    }

    @Test
    void aListRuleIsSentAsItsJsonText() {
        ListSettings lists = ListSettings.standalone();
        Map<String, String> values = RuleBroadcast.values(lists.settings).get(0).values();

        assertEquals(Map.of("bannedWords", "[\"creeper\"]", "blocks", "[\"minecraft:stone\"]", "heights", "[64]"), values);
    }
}
