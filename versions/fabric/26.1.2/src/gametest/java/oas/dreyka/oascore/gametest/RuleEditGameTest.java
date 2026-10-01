package oas.dreyka.oascore.gametest;

import oas.dreyka.oascore.gametest.demo.DemoOptions;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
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
import oas.dreyka.oascore.config.io.ConfigPaths;
import oas.dreyka.oascore.config.sync.RuleEdits;
import oas.dreyka.oascore.config.sync.payload.EditResultPayload;
import oas.dreyka.oascore.config.sync.payload.EditRulePayload;

public final class RuleEditGameTest {
    private static final Path RULES = ConfigPaths.of(FabricLoader.getInstance().getConfigDir().resolve("oas"),
        DemoOptions.MOD_ID).file(Side.RULES);

    @GameTest(maxTicks = 200)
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

    private static EditResultPayload edit(MinecraftServer server, ServerPlayer player, int value) {
        EditRulePayload payload = new EditRulePayload(DemoOptions.MOD_ID, "sleepDistance", String.valueOf(value));
        return RuleEdits.handle(server, player, payload, ConfigRegistry.global());
    }
}
