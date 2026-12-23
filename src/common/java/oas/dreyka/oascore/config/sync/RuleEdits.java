package oas.dreyka.oascore.config.sync;

import java.util.List;
import java.util.Optional;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.api.option.Refusal;
import oas.dreyka.oascore.config.ConfigRegistry;
import oas.dreyka.oascore.config.EditKey;
import oas.dreyka.oascore.config.EditOutcome;
import oas.dreyka.oascore.config.ModSettings;
import oas.dreyka.oascore.config.ModTexts;
import oas.dreyka.oascore.config.Setting;
import oas.dreyka.oascore.config.storage.LogText;
import oas.dreyka.oascore.config.sync.payload.EditResultPayload;
import oas.dreyka.oascore.config.sync.payload.EditRulePayload;
import oas.dreyka.oascore.config.sync.payload.schema.ModSchema;
import oas.dreyka.oascore.config.sync.payload.RulesSchemaPayload;
import oas.dreyka.oascore.game.Players;
import oas.dreyka.oascore.platform.SteadyClock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Applies the edits sent by players, after checking their rights and their pace. */
public final class RuleEdits {
    private static final Logger LOGGER = LoggerFactory.getLogger("OasCore");
    private static final int UNKNOWN_ECHO = 64;
    private static final String NOT_SAVED = ", not saved, the settings file could not be written";
    private static final ReportedOnce REPORTED_LEFT_OUT = new ReportedOnce();
    private static final EditRate RATE = new EditRate(SteadyClock::millis);

    private RuleEdits() {
    }

    public static RulesSchemaPayload schemaFor(MinecraftServer server, ServerPlayer player, ConfigRegistry registry,
                                               ModTexts texts) {
        List<ModSettings> rules = withRules(registry);
        List<ModSettings> allowed = rules.stream()
            .filter(settings -> EditPermission.canEdit(server, player, settings.rulesLevel()))
            .toList();
        boolean canEdit = rules.isEmpty()
            ? EditPermission.canEdit(server, player, ModSettings.DEFAULT_RULES_LEVEL)
            : !allowed.isEmpty();
        if (!canEdit) {
            return new RulesSchemaPayload(false, List.of());
        }
        return rulesSchema(allowed, texts, Players.language(player));
    }

    static List<ModSettings> withRules(ConfigRegistry registry) {
        return registry.registered().stream().filter(settings -> settings.hasSide(Side.RULES)).toList();
    }

    static RulesSchemaPayload rulesSchema(List<ModSettings> allowed, ModTexts texts, String language) {
        List<ModSchema> mods = allowed.stream()
            .map(settings -> SchemaBuilder.build(settings, Side.RULES, texts, language))
            .toList();
        return new RulesSchemaPayload(true, SchemaBuilder.fit(mods, RuleEdits::reportLeftOut));
    }

    private static void reportLeftOut(ModSchema mod) {
        if (REPORTED_LEFT_OUT.firstTime(mod.modId() + "#" + mod.hashCode())) {
            LOGGER.warn("{} is left out of the rules screen, its settings do not fit in one packet", mod.modId());
        }
    }

    /** Empty past the first refusal of a flood: answering each edit would cost the server what the limit saves. */
    public static Optional<EditResultPayload> handle(MinecraftServer server, ServerPlayer player, EditRulePayload edit,
                                                     ConfigRegistry registry) {
        if (!RATE.allows(player.getUUID())) {
            return RATE.answersRefusal(player.getUUID()) ? Optional.of(refusedTooFast(edit, registry)) : Optional.empty();
        }
        if (!EditPermission.canEdit(server, player, EditPermission.level(registry, edit.modId()))) {
            return Optional.of(refusedWithoutRights(edit, registry));
        }
        String before = rule(edit, registry).map(setting -> setting.currentText(EditKey.of(edit.key()).part())).orElse("");
        EditOutcome outcome = registry.edit(edit.modId(), edit.key(), edit.text(), Side.RULES);
        changeLine(Players.name(player), edit, before, outcome).ifPresent(line -> {
            if (outcome.isAccepted()) {
                LOGGER.info("{}", line);
            } else {
                LOGGER.warn("{}", line);
            }
        });
        return Optional.of(EditResultPayload.of(edit.modId(), edit.key(), outcome));
    }

    static Optional<String> changeLine(String player, EditRulePayload edit, String before, EditOutcome outcome) {
        boolean notSaved = outcome.refusal().filter(refusal -> refusal.reason() == Refusal.Reason.NOT_SAVED).isPresent();
        if (outcome.currentText().equals(before) || !(outcome.isAccepted() || notSaved)) {
            return Optional.empty();
        }
        String line = player + " set " + edit.modId() + " " + edit.key() + " to " + outcome.currentText();
        return Optional.of(LogText.oneLine(notSaved ? line + NOT_SAVED : line));
    }

    private static Optional<Setting<?>> rule(EditRulePayload edit, ConfigRegistry registry) {
        return registry.find(edit.modId()).flatMap(settings -> settings.find(EditKey.of(edit.key()).option()))
            .filter(found -> found.side() == Side.RULES);
    }

    static EditResultPayload refusedTooFast(EditRulePayload edit, ConfigRegistry registry) {
        return refused(edit, registry, Refusal.Reason.TOO_FAST);
    }

    public static EditResultPayload refusedWithoutRights(EditRulePayload edit, ConfigRegistry registry) {
        return refused(edit, registry, Refusal.Reason.NOT_ALLOWED);
    }

    private static EditResultPayload refused(EditRulePayload edit, ConfigRegistry registry, Refusal.Reason reason) {
        Optional<Setting<?>> setting = registry.find(edit.modId()).flatMap(settings -> settings.find(EditKey.of(edit.key()).option()));
        String current = rule(edit, registry).map(found -> found.currentText(EditKey.of(edit.key()).part())).orElse("");
        EditOutcome refused = EditOutcome.refused(current, Refusal.of(reason));
        if (setting.isEmpty()) {
            String modId = SchemaBuilder.cut(edit.modId(), UNKNOWN_ECHO);
            return EditResultPayload.of(modId, SchemaBuilder.cut(edit.key(), UNKNOWN_ECHO), refused);
        }
        return EditResultPayload.of(edit.modId(), edit.key(), refused);
    }
}
