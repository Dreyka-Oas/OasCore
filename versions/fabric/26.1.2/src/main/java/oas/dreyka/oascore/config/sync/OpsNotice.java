package oas.dreyka.oascore.config.sync;

import java.nio.file.Path;
import java.util.Map;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.boot.text.LangFile;
import oas.dreyka.oascore.config.ConfigRegistry;
import oas.dreyka.oascore.config.ModSettings;
import oas.dreyka.oascore.config.ModTexts;
import oas.dreyka.oascore.config.io.ConfigPaths;
import oas.dreyka.oascore.config.io.LoadReport;
import oas.dreyka.oascore.config.watch.BrokenFile;

public final class OpsNotice {
    private static final Map<String, String> ENGLISH = LangFile.read(ModTexts.ENGLISH);

    private OpsNotice() {
    }

    public static void onJoin(MinecraftServer server, ServerPlayer player, ConfigRegistry registry, ModTexts texts) {
        if (!EditPermission.canEdit(server, player)) {
            return;
        }
        for (ModSettings settings : registry.registered()) {
            String modId = settings.modId();
            registry.lastRulesReport(modId).filter(LoadReport::hasProblems).ifPresent(report ->
                player.sendSystemMessage(message("oascore.notice.load_problems", texts.name(modId),
                    report.problems().size(), shownPath(modId, report.file()))));
        }
    }

    public static void brokenFile(MinecraftServer server, BrokenFile file, ModTexts texts) {
        if (!file.file().getFileName().toString().equals(ConfigPaths.fileName(file.modId(), Side.RULES))) {
            return;
        }
        Component message = message("oascore.notice.broken_file", texts.name(file.modId()),
            shownPath(file.modId(), file.file()));
        server.getPlayerList().getPlayers().stream()
            .filter(player -> EditPermission.canEdit(server, player))
            .forEach(player -> player.sendSystemMessage(message));
    }

    private static String shownPath(String modId, Path file) {
        return "config/oas/" + modId + "/" + file.getFileName();
    }

    private static Component message(String key, Object... arguments) {
        return Component.translatableWithFallback(key, ENGLISH.get(key), arguments);
    }
}
