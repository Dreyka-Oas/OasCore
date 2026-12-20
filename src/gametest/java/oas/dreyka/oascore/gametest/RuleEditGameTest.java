package oas.dreyka.oascore.gametest;

import oas.dreyka.oascore.demo.DemoOptions;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.config.ConfigRegistry;
import oas.dreyka.oascore.config.ModSettings;
import oas.dreyka.oascore.config.io.ConfigPaths;
import oas.dreyka.oascore.config.sync.RuleBroadcast;
import oas.dreyka.oascore.config.sync.RuleEdits;
import oas.dreyka.oascore.config.sync.payload.EditResultPayload;
import oas.dreyka.oascore.config.sync.payload.EditRulePayload;

public final class RuleEditGameTest {
    private static final Path RULES = ConfigPaths.of(FabricLoader.getInstance().getConfigDir().resolve("oas"),
        DemoOptions.MOD_ID).file(Side.RULES);

    // The test server runs its ticks as fast as it can, while a hand edit is noticed in real time: 200 ticks can pass
    // before the file is read.
    @GameTest(maxTicks = 20_000)
    public void onlyOperatorsChangeRulesAndHandEditsApply(GameTestHelper helper) throws IOException {
        MinecraftServer server = helper.getLevel().getServer();
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        int before = DemoOptions.SLEEP_DISTANCE.get();
        int wanted = before == 100 ? 120 : 100;
        AtomicInteger heard = new AtomicInteger();
        DemoOptions.SLEEP_DISTANCE.onChange(heard::incrementAndGet);

        EditResultPayload refused = edit(server, player, wanted);
        helper.assertValueEqual(refused.reason(), "NOT_ALLOWED", "reason given to a player without rights");
        helper.assertValueEqual(DemoOptions.SLEEP_DISTANCE.get(), before, "sleepDistance after a refused edit");

        server.getPlayerList().op(player.nameAndId(), Optional.of(LevelBasedPermissionSet.GAMEMASTER), Optional.empty());
        EditResultPayload accepted = edit(server, player, wanted);
        anOperatorSetsAListRuleThatIsSavedAndBroadcast(helper, server, player);
        server.getPlayerList().deop(player.nameAndId());
        helper.assertValueEqual(accepted.reason(), "", "reason given to an operator");
        helper.assertValueEqual(DemoOptions.SLEEP_DISTANCE.get(), wanted, "sleepDistance after an accepted edit");
        helper.assertValueEqual(heard.get(), 1, "change notices heard by the mod");
        helper.assertTrue(Files.readString(RULES).contains("\"sleepDistance\": " + wanted), "the rules file holds the new value");

        int handValue = DemoOptions.MAX_SLEEPERS.get() == 300 ? 301 : 300;
        Files.writeString(RULES, Files.readString(RULES)
            .replace("\"maxSleepers\": " + DemoOptions.MAX_SLEEPERS.get(), "\"maxSleepers\": " + handValue));
        helper.succeedWhen(() ->
            helper.assertValueEqual(DemoOptions.MAX_SLEEPERS.get(), handValue, "maxSleepers after a hand edit"));
    }

    private static void anOperatorSetsAListRuleThatIsSavedAndBroadcast(GameTestHelper helper, MinecraftServer server,
                                                                       ServerPlayer operator) throws IOException {
        List<String> wanted = DemoOptions.BANNED_WORDS.get().contains("ghast") ? List.of("creeper", "blaze") : List.of("creeper", "ghast");
        String text = DemoOptions.BANNED_WORDS.format(wanted);
        EditRulePayload payload = new EditRulePayload(DemoOptions.MOD_ID, "bannedWords", text);

        EditResultPayload accepted = RuleEdits.handle(server, operator, payload, ConfigRegistry.global());

        helper.assertValueEqual(accepted.reason(), "", "reason given to an operator setting a list");
        helper.assertValueEqual(DemoOptions.BANNED_WORDS.get(), wanted, "bannedWords after an accepted edit");
        helper.assertTrue(Files.readString(RULES).replaceAll("\\s", "").contains("\"bannedWords\":" + text),
            "the rules file holds the new list");
        ModSettings settings = ConfigRegistry.global().find(DemoOptions.MOD_ID).orElseThrow();
        helper.assertTrue(RuleBroadcast.values(settings).stream().anyMatch(values -> text.equals(values.values().get("bannedWords"))),
            "the rule values sent to players carry the new list");
    }

    private static EditResultPayload edit(MinecraftServer server, ServerPlayer player, int value) {
        EditRulePayload payload = new EditRulePayload(DemoOptions.MOD_ID, "sleepDistance", String.valueOf(value));
        return RuleEdits.handle(server, player, payload, ConfigRegistry.global());
    }
}
