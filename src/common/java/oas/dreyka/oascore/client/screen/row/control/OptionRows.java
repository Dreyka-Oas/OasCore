package oas.dreyka.oascore.client.screen.row.control;

import java.util.List;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.client.screen.RowHost;
import oas.dreyka.oascore.client.screen.ScreenTexts;
import oas.dreyka.oascore.client.screen.row.HeadingRow;
import oas.dreyka.oascore.client.screen.row.ListRow;
import oas.dreyka.oascore.client.screen.widget.SliderScale;
import oas.dreyka.oascore.config.ConfigRegistry;
import oas.dreyka.oascore.config.Setting;
import oas.dreyka.oascore.config.sync.payload.schema.OptionSchema;

/** The rows of the options of one mod, each category under its heading. */
public final class OptionRows {
    private OptionRows() {
    }

    public static void add(List<ListRow> rows, RowHost host, String modId, List<OptionSchema> modOptions) {
        String category = "";
        for (OptionSchema option : modOptions) {
            if (!option.category().equals(category)) {
                category = option.category();
                rows.add(HeadingRow.category(new HeadingRow.Section(modId, category), ScreenTexts.categoryTitle(modId, option),
                    side(modId, option), host.getFont()::width));
            }
            rows.add(rowFor(host, modId, option));
        }
    }

    private static Side side(String modId, OptionSchema option) {
        if (!option.display()) {
            return Side.RULES;
        }
        return ConfigRegistry.global().find(modId).flatMap(settings -> settings.find(option.optionKey()))
            .map(Setting::side).orElse(Side.LOCAL);
    }

    private static ListRow rowFor(RowHost host, String modId, OptionSchema option) {
        return switch (option.kind()) {
            case BOOL -> new ToggleRow(host, modId, option);
            case CHOICE -> new ChoiceRow(host, modId, option);
            case TEXT -> new FieldRow(host, modId, option);
            case INTEGER, DECIMAL -> SliderScale.fits(option)
                ? new SliderRow(host, modId, option)
                : new FieldRow(host, modId, option);
            case FLAGS -> new FlagsRow(host, modId, option);
            case LIST -> new EntriesRow(host, modId, option);
        };
    }
}
