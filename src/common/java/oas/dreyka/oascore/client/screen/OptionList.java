package oas.dreyka.oascore.client.screen;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.network.chat.Component;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.client.screen.row.HeadingRow;
import oas.dreyka.oascore.client.screen.row.ListRow;
import oas.dreyka.oascore.client.screen.row.OptionRow;
import oas.dreyka.oascore.client.screen.row.control.ChoiceRow;
import oas.dreyka.oascore.client.screen.row.control.EntriesRow;
import oas.dreyka.oascore.client.screen.row.control.FieldRow;
import oas.dreyka.oascore.client.screen.row.control.FlagsRow;
import oas.dreyka.oascore.client.screen.row.control.SliderRow;
import oas.dreyka.oascore.client.screen.row.control.ToggleRow;
import oas.dreyka.oascore.client.screen.widget.SliderScale;
import oas.dreyka.oascore.client.view.KeyPress;
import oas.dreyka.oascore.client.view.ScrollList;
import oas.dreyka.oascore.client.view.ScrollRow;
import oas.dreyka.oascore.config.ConfigRegistry;
import oas.dreyka.oascore.config.Setting;
import oas.dreyka.oascore.config.sync.payload.OptionSchema;

public final class OptionList extends ScrollList<ListRow> {
    public static final int ROW_HEIGHT = 24;
    public static final int STACKED_ROW_HEIGHT = 36;
    private static final int MAX_ROW_WIDTH = 440;
    private static final int LIST_SIDES = 16;
    private static final int READING_PART = 3;

    private final RowHost host;

    public OptionList(RowHost host) {
        super(false, host.rowHeight());
        this.host = host;
    }

    @Override
    protected int rowWidth() {
        return rowWidth(getWidth());
    }

    @Override
    protected boolean takesKey(KeyPress key) {
        return key.isConfirmation() && focusedRow().filter(OptionRow::confirmEdit).isPresent();
    }

    /** The option the keyboard is on. */
    Optional<OptionRow> focusedRow() {
        return optionRows().filter(row -> row.widgets().contains(getFocused())).findFirst();
    }

    private Stream<OptionRow> optionRows() {
        return rows().stream().filter(OptionRow.class::isInstance).map(OptionRow.class::cast);
    }

    static int rowContentWidth(int listWidth) {
        return rowWidth(listWidth) - 2 * ScrollRow.PADDING;
    }

    private static int rowWidth(int listWidth) {
        return Math.min(listWidth - LIST_SIDES, MAX_ROW_WIDTH);
    }

    public void flush() {
        optionRows().forEach(OptionRow::flush);
    }

    public void valueChanged() {
        optionRows().forEach(OptionRow::otherValueChanged);
    }

    public void show(Map<String, List<OptionSchema>> options) {
        flush();
        List<ListRow> rows = new ArrayList<>();
        options.forEach((modId, modOptions) -> {
            if (options.size() > 1) {
                rows.add(HeadingRow.mod(modId, Component.literal(host.model().modName(modId)), host.getFont()::width));
            }
            addOptionRows(rows, modId, modOptions);
        });
        show(rows);
        scrollTo(0);
    }

    public void scrollTo(String modId, String category) {
        rows().stream().filter(row -> row.isHeading(modId, category)).findFirst().ifPresent(this::scrollToTop);
    }

    public boolean showsWhole(ListRow target) {
        double top = above(target) - scroll();
        return rows().contains(target) && top >= 0 && top + target.height() <= getHeight();
    }

    public boolean showsSection(String modId, String category) {
        List<HeadingRow> headings = rows().stream()
            .filter(HeadingRow.class::isInstance).map(HeadingRow.class::cast).toList();
        int index = sectionInView(headings.stream().map(HeadingRow::y).toList(), getY(), getHeight(),
            scroll(), maxScroll());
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
                : top <= listTop + listHeight / READING_PART;
            if (counts) {
                chosen = index;
            }
        }
        return atEnd && chosen < 0 ? chosen(headingTops, listTop, listHeight, false) : chosen;
    }

    public Optional<OptionRow> row(String modId, String key) {
        return optionRows().filter(row -> row.modId().equals(modId) && row.key().equals(key)).findFirst();
    }

    private void addOptionRows(List<ListRow> rows, String modId, List<OptionSchema> modOptions) {
        String category = "";
        for (OptionSchema option : modOptions) {
            if (!option.category().equals(category)) {
                category = option.category();
                rows.add(HeadingRow.category(modId, category, ScreenTexts.categoryTitle(modId, option),
                    side(modId, option), host.getFont()::width));
            }
            rows.add(rowFor(modId, option));
        }
    }

    private static Side side(String modId, OptionSchema option) {
        if (!option.display()) {
            return Side.RULES;
        }
        return ConfigRegistry.global().find(modId).flatMap(settings -> settings.find(option.optionKey()))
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
            case FLAGS -> new FlagsRow(host, modId, option);
            case LIST -> new EntriesRow(host, modId, option);
        };
    }
}
