package oas.dreyka.oascore.client.screen.model;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import oas.dreyka.oascore.api.option.FlagLine;
import oas.dreyka.oascore.api.option.Refusal;
import oas.dreyka.oascore.client.screen.model.list.PendingEntries;
import oas.dreyka.oascore.client.sync.SettingEditor;
import oas.dreyka.oascore.config.EditKey;
import oas.dreyka.oascore.config.EditOutcome;
import oas.dreyka.oascore.config.sync.payload.schema.ModSchema;
import oas.dreyka.oascore.config.sync.payload.schema.OptionSchema;
import oas.dreyka.oascore.config.sync.payload.RulesSchemaPayload;

/** The settings the screen shows, and the editor each one goes to. */
public final class ScreenModel {
    private static final SettingEditor NO_RULES = (modId, key, text, done) ->
        done.accept(EditOutcome.refused("", Refusal.of(Refusal.Reason.NOT_ALLOWED)));

    private final Map<String, ModSchema> rules = new LinkedHashMap<>();
    private final Map<String, ModSchema> display = new LinkedHashMap<>();
    private final Map<String, PendingEntries> pending = new HashMap<>();
    private final SettingEditor rulesEditor;
    private final SettingEditor displayEditor;
    private State state;

    private ScreenModel(State state, EditedMods rules, EditedMods display) {
        this.state = state;
        this.rulesEditor = rules.editor();
        this.displayEditor = display.editor();
        rules.mods().forEach(mod -> this.rules.put(mod.modId(), DrawableOptions.drawn(mod)));
        display.mods().forEach(mod -> this.display.put(mod.modId(), DrawableOptions.drawn(mod)));
    }

    private record EditedMods(List<ModSchema> mods, SettingEditor editor) {
    }

    /** A new connection reports again the options the screen cannot draw. */
    public static void forgetLeftOutOptions() {
        DrawableOptions.forgetReported();
    }

    public static ScreenModel local(List<ModSchema> rules, List<ModSchema> display, SettingEditor rulesEditor,
                                    SettingEditor displayEditor) {
        return new ScreenModel(State.LOCAL, new EditedMods(rules, rulesEditor), new EditedMods(display, displayEditor));
    }

    public static ScreenModel awaitingServer(List<ModSchema> display, SettingEditor serverEditor,
                                             SettingEditor displayEditor) {
        return new ScreenModel(State.WAITING, new EditedMods(List.of(), serverEditor), new EditedMods(display, displayEditor));
    }

    public static ScreenModel withoutOasCore(List<ModSchema> display, SettingEditor displayEditor) {
        return new ScreenModel(State.NO_OASCORE, new EditedMods(List.of(), NO_RULES), new EditedMods(display, displayEditor));
    }

    public void acceptServer(RulesSchemaPayload payload) {
        rules.clear();
        payload.mods().forEach(mod -> rules.put(mod.modId(), DrawableOptions.keep(mod)));
        state = payload.canEdit() ? State.SERVER : State.DISPLAY_ONLY;
    }

    public State state() {
        return state;
    }

    public List<String> modIds() {
        Set<String> modIds = new LinkedHashSet<>(rules.keySet());
        modIds.addAll(display.keySet());
        return modIds.stream()
            .sorted(Comparator.comparing((String modId) -> modName(modId).toLowerCase(Locale.ROOT))
                .thenComparing(modId -> modId))
            .toList();
    }

    public String modName(String modId) {
        return Optional.ofNullable(rules.get(modId))
            .or(() -> Optional.ofNullable(display.get(modId)))
            .map(ModSchema::name)
            .orElse(modId);
    }

    public List<OptionSchema> options(String modId) {
        List<OptionSchema> options = new ArrayList<>();
        Optional.ofNullable(rules.get(modId)).ifPresent(mod -> options.addAll(mod.options()));
        Optional.ofNullable(display.get(modId)).ifPresent(mod -> options.addAll(mod.options()));
        return options;
    }

    /** The flags a line without its own gets from the nearest line above it that has some. */
    public Set<String> inheritedFlags(String modId, OptionSchema line) {
        Map<String, OptionSchema> lines = new HashMap<>();
        options(modId).forEach(option -> lines.put(option.key(), option));
        OptionSchema above = line;
        // A line is met once at most: a server sending two lines that are each other's parent cannot hang the screen.
        while (above != null && lines.remove(above.key()) != null) {
            if (above != line && !FlagTexts.isInherited(above.currentText())) {
                return FlagTexts.blocked(above.currentText(), above.choices());
            }
            above = lines.get(EditKey.of(line.optionKey(), above.line().map(FlagLine::parent).orElse("")));
        }
        return Set.of();
    }

    public SettingEditor editorFor(OptionSchema option) {
        return option.display() ? displayEditor : rulesEditor;
    }

    public PendingEntries pending(String modId, String key) {
        return pending.computeIfAbsent(modId + "/" + key, id -> new PendingEntries());
    }

    public void updateCurrent(String modId, OptionSchema option, String text) {
        (option.display() ? display : rules).computeIfPresent(modId, (id, mod) -> mod.withCurrent(option.key(), text));
    }

    public enum State {
        LOCAL,
        WAITING,
        SERVER,
        DISPLAY_ONLY,
        NO_OASCORE
    }
}
