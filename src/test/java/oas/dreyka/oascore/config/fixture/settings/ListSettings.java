package oas.dreyka.oascore.config.fixture.settings;

import java.util.List;
import oas.dreyka.oascore.api.OasOptions;
import oas.dreyka.oascore.api.OptionGroup;
import oas.dreyka.oascore.api.TestOptions;
import oas.dreyka.oascore.api.option.ListOption;
import oas.dreyka.oascore.api.option.list.IdKind;
import oas.dreyka.oascore.config.ModSettings;

/** Settings with one list of each kind the tests need. */
public final class ListSettings {
    public final ModSettings settings;
    public final ListOption<String> bannedWords;
    public final ListOption<String> blocks;
    public final ListOption<Integer> heights;
    public final ListOption<String> greetings;

    public ListSettings(ModSettings settings) {
        this.settings = settings;
        OasOptions options = TestOptions.wrap(settings);
        OptionGroup general = options.rules("general");
        bannedWords = general.textList("bannedWords", List.of("creeper"), 16);
        blocks = general.idList("blocks", IdKind.BLOCK, List.of("stone"), 8);
        heights = general.integerList("heights", List.of(64), 0, 320);
        greetings = options.display("display").textList("greetings", List.of("hi"), 32);
    }

    public static ListSettings standalone() {
        return new ListSettings(new ModSettings("lists"));
    }
}
