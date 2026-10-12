package oas.dreyka.oascore.client.screen;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.network.chat.Component;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.client.screen.row.HeadingRow;
import oas.dreyka.oascore.client.screen.row.ListRow;
import oas.dreyka.oascore.client.screen.row.OptionRow;
import oas.dreyka.oascore.client.screen.row.control.ChoiceRow;
import oas.dreyka.oascore.client.screen.row.control.EntriesRow;
import oas.dreyka.oascore.client.screen.row.control.FieldRow;
import oas.dreyka.oascore.client.screen.row.control.SliderRow;
import oas.dreyka.oascore.client.screen.row.control.ToggleRow;
import oas.dreyka.oascore.client.screen.widget.SliderScale;
import oas.dreyka.oascore.config.ConfigRegistry;
import oas.dreyka.oascore.config.Setting;
import oas.dreyka.oascore.config.sync.payload.OptionSchema;

public final class OptionList extends ContainerObjectSelectionList<ListRow> {
    public static final int ROW_HEIGHT = 24;
    public static final int STACKED_ROW_HEIGHT = 36;
    private static final int MAX_ROW_WIDTH = 440;

    private final RowHost host;

    public OptionList(Minecraft minecraft, RowHost host, int rowHeight) {
        super(minecraft, 0, 0, 0, rowHeight);
        this.host = host;
    }

    @Override
    public int getRowWidth() {
        return rowWidth(width);
    }

    static int rowContentWidth(int listWidth) {
        return rowWidth(listWidth) - 2 * Entry.CONTENT_PADDING;
    }

    private static int rowWidth(int listWidth) {
        return Math.min(listWidth - 16, MAX_ROW_WIDTH);
    }

    public void flush() {
        children().stream().filter(OptionRow.class::isInstance).map(OptionRow.class::cast).forEach(OptionRow::flush);
    }

    public void show(Map<String, List<OptionSchema>> options) {
        flush();
        List<ListRow> rows = new ArrayList<>();
        options.forEach((modId, modOptions) -> {
            if (options.size() > 1) {
                rows.add(HeadingRow.mod(modId, Component.literal(host.model().modName(modId)), minecraft.font::width));
            }
            addOptionRows(rows, modId, modOptions);
        });
        clearEntries();
        rows.forEach(row -> addEntry(row, row instanceof HeadingRow heading ? heading.height() : defaultEntryHeight));
        setScrollAmount(0);
    }

    public void scrollTo(String modId, String category) {
        children().stream().filter(row -> row.isHeading(modId, category)).findFirst().ifPresent(this::scrollTo);
    }

    public void scrollTo(ListRow target) {
        int above = 0;
        for (ListRow row : children()) {
            if (row == target) {
                setScrollAmount(above);
                return;
            }
            above += row.getHeight();
        }
    }

    public boolean showsWhole(ListRow target) {
        int above = 0;
        for (ListRow row : children()) {
            if (row == target) {
                double top = above - scrollAmount();
                return top >= 0 && top + row.getHeight() <= getHeight();
            }
            above += row.getHeight();
        }
        return false;
    }

    public boolean showsSection(String modId, String category) {
        List<HeadingRow> headings = children().stream()
            .filter(HeadingRow.class::isInstance).map(HeadingRow.class::cast).toList();
        int index = sectionInView(headings.stream().map(HeadingRow::getY).toList(), getY(), getHeight(),
            scrollAmount(), maxScrollAmount());
        return index >= 0 && headings.get(index).isHeading(modId, category);
    }

    static int sectionInView(List<Integer> headingTops, int listTop, int listHeight, double scroll, int maxScroll) {
        return chosen(headingTops, listTop, listHeight, maxScroll > 0 && scroll >= maxScroll);
    }

    private static int chosen(List<Integer> headingTops, int listTop, int listHeight, boolean atEnd) {
        int chosen = -1;
        for (int index = 0; index < headingTops.size(); index++) {
            int top = headingTops.get(index);
            boolean counts = atEnd
                ? top >= listTop && top < listTop + listHeight
                : top <= listTop + listHeight / 3;
            if (counts) {
                chosen = index;
            }
        }
        return atEnd && chosen < 0 ? chosen(headingTops, listTop, listHeight, false) : chosen;
    }

    public Optional<OptionRow> row(String modId, String key) {
        return children().stream()
            .filter(OptionRow.class::isInstance)
            .map(OptionRow.class::cast)
            .filter(row -> row.modId().equals(modId) && row.key().equals(key))
            .findFirst();
    }

    private void addOptionRows(List<ListRow> rows, String modId, List<OptionSchema> modOptions) {
        String category = "";
        for (OptionSchema option : modOptions) {
            if (!option.category().equals(category)) {
                category = option.category();
                rows.add(HeadingRow.category(modId, category, ScreenTexts.categoryTitle(modId, option),
                    side(modId, option), minecraft.font::width));
            }
            rows.add(rowFor(modId, option));
        }
    }

    private static Side side(String modId, OptionSchema option) {
        if (!option.display()) {
            return Side.RULES;
        }
        return ConfigRegistry.global().find(modId).flatMap(settings -> settings.find(option.key()))
            .map(Setting::side).orElse(Side.LOCAL);
    }

    private ListRow rowFor(String modId, OptionSchema option) {
        return switch (option.kind()) {
            case BOOL -> new ToggleRow(host, modId, option);
            case CHOICE -> new ChoiceRow(host, modId, option);
            case TEXT -> new FieldRow(host, modId, option);
            case INTEGER, DECIMAL -> SliderScale.fits(option)
                ? new SliderRow(host, modId, option)
                : new FieldRow(host, modId, option);
            case LIST -> new EntriesRow(host, modId, option);
        };
    }
}
