package oas.dreyka.oascore.config.sync;

import java.nio.file.Path;
import java.util.Map;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.config.LangFile;
import oas.dreyka.oascore.config.ConfigRegistry;
import oas.dreyka.oascore.config.ModSettings;
import oas.dreyka.oascore.config.ModTexts;
import oas.dreyka.oascore.config.io.ConfigPaths;
import oas.dreyka.oascore.config.io.LoadReport;
import oas.dreyka.oascore.config.watch.BrokenFile;

/** Tells the operators about broken files and problems found. */
public final class OpsNotice {
    private static final String LOAD_PROBLEMS = "oascore.notice.load_problems";
    private static final Map<String, String> ENGLISH = LangFile.read(ModTexts.ENGLISH);

    private OpsNotice() {
    }

    public static void onJoin(MinecraftServer server, ServerPlayer player, ConfigRegistry registry, ModTexts texts) {
        for (ModSettings settings : registry.registered()) {
            if (!EditPermission.canEdit(server, player, settings.rulesLevel())) {
                continue;
            }
            String modId = settings.modId();
            registry.lastRulesReport(modId).filter(report -> report.faults() > 0).ifPresent(report ->
                player.sendSystemMessage(message(LOAD_PROBLEMS, texts.name(modId),
                    report.faults(), shownPath(modId, report.file()))));
        }
    }

    public static void brokenFile(MinecraftServer server, BrokenFile file, ConfigRegistry registry,
                                  ModTexts texts) {
        if (isRules(file.modId(), file.file())) {
            tellOperators(server, EditPermission.level(registry, file.modId()), message("oascore.notice.broken_file", texts.name(file.modId()),
                shownPath(file.modId(), file.file())));
        }
    }

    public static void problemsFound(MinecraftServer server, String modId, LoadReport report, ConfigRegistry registry,
                                     ModTexts texts) {
        if (report.faults() > 0 && isRules(modId, report.file())) {
            tellOperators(server, EditPermission.level(registry, modId), message(LOAD_PROBLEMS, texts.name(modId), report.faults(),
                shownPath(modId, report.file())));
        }
    }

    private static boolean isRules(String modId, Path file) {
        return file.getFileName().toString().equals(ConfigPaths.fileName(modId, Side.RULES));
    }

    private static void tellOperators(MinecraftServer server, int level, Component message) {
        server.getPlayerList().getPlayers().stream()
            .filter(player -> EditPermission.canEdit(server, player, level))
            .forEach(player -> player.sendSystemMessage(message));
    }

    private static String shownPath(String modId, Path file) {
        return "config/oas/" + modId + "/" + file.getFileName();
    }

    private static Component message(String key, Object... arguments) {
        return Component.translatableWithFallback(key, ENGLISH.get(key), arguments);
    }
}
