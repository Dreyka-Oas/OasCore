package oas.dreyka.oascore.gametest.screen;

import oas.dreyka.oascore.gametest.demo.DemoOptions;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.network.chat.Component;
import oas.dreyka.oascore.client.screen.ConfigScreen;
import oas.dreyka.oascore.client.screen.OptionList;
import oas.dreyka.oascore.client.screen.column.ModColumn;
import oas.dreyka.oascore.client.screen.model.ScreenModel;
import oas.dreyka.oascore.client.screen.row.OptionRow;
import oas.dreyka.oascore.client.screen.widget.CommitBox;
import oas.dreyka.oascore.client.screen.widget.NumberSlider;
import org.lwjgl.glfw.GLFW;

public final class ScreenSteps {
    private ScreenSteps() {
    }

    public static void await(ClientGameTestContext context, String what, Predicate<Minecraft> done) {
        try {
            context.waitFor(done);
        } catch (AssertionError timedOut) {
            throw new AssertionError("Timed out waiting until " + what, timedOut);
        }
    }

    public static void check(boolean holds, String what) {
        if (!holds) {
            throw new AssertionError("Expected " + what);
        }
    }

    public static OptionRow readyRow(ClientGameTestContext context, ConfigScreen screen, String key) {
        return reveal(context, screen, key, row -> {
            if (!list(screen).showsWhole(row)) {
                list(screen).scrollTo(row);
            }
        });
    }

    public static OptionRow scrollToRow(ClientGameTestContext context, ConfigScreen screen, String key, String category) {
        return reveal(context, screen, key, row -> list(screen).scrollTo(DemoOptions.MOD_ID, category));
    }

    private static OptionRow reveal(ClientGameTestContext context, ConfigScreen screen, String key,
                                    Consumer<OptionRow> scroll) {
        await(context, key + " shows with the server's rules", client -> client.screen == screen
            && screen.model().state() == ScreenModel.State.SERVER && list(screen).row(DemoOptions.MOD_ID, key).isPresent());
        context.runOnClient(client -> scroll.accept(list(screen).row(DemoOptions.MOD_ID, key).orElseThrow()));
        context.waitTick();
        await(context, key + " to be scrolled into view and drawn", client -> list(screen).row(DemoOptions.MOD_ID, key)
            .filter(row -> isDrawnInside(row, list(screen))).isPresent());
        return context.computeOnClient(client -> list(screen).row(DemoOptions.MOD_ID, key).orElseThrow());
    }

    private static boolean isDrawnInside(OptionRow row, OptionList list) {
        List<AbstractWidget> controls = row.children().stream().map(AbstractWidget.class::cast).toList();
        return row.getY() >= list.getY() && row.getY() + row.getHeight() <= list.getBottom() && !controls.isEmpty()
            && controls.stream().allMatch(control -> control.getY() >= row.getY()
                && control.getBottom() <= row.getY() + row.getHeight() && control.getX() > 0);
    }

    public static void focus(ClientGameTestContext context, ConfigScreen screen, OptionRow row,
                             GuiEventListener control) {
        context.runOnClient(client -> ComponentPath.path(screen,
            ComponentPath.path(list(screen), ComponentPath.path(row, ComponentPath.leaf(control)))).applyFocus(true));
    }

    public static CommitBox openBox(ClientGameTestContext context, ConfigScreen screen, OptionRow row) {
        CommitBox box = row.valueBox().orElseThrow();
        GuiEventListener control = context.computeOnClient(client -> row.children().getFirst());
        focus(context, screen, row, control);
        if (control instanceof NumberSlider) {
            context.getInput().pressKey(GLFW.GLFW_KEY_ENTER);
            await(context, row.key() + " to swap its slider for the box", client -> row.children().getFirst() == box);
        }
        check(context.computeOnClient(client -> box.isFocused()), "the box of " + row.key() + " focused");
        return box;
    }

    public static void refuse(ClientGameTestContext context, ConfigScreen screen, String key, String text) {
        OptionRow row = readyRow(context, screen, key);
        CommitBox box = openBox(context, screen, row);
        context.runOnClient(client -> box.setValue(""));
        context.getInput().typeChars(text);
        context.getInput().pressKey(GLFW.GLFW_KEY_ENTER);
        await(context, "the server refuses " + text + " for " + key, client -> screen.overlay().showsRefusal());
        context.runOnClient(client -> {
            check(box.isRefused(), "the box of " + key + " marked refused");
            Component reason = Component.translatable("oascore.refusal.out_of_bounds", "8", "256");
            Component name = Component.translatable(DemoOptions.MOD_ID + ".config." + key);
            String line = Component.translatable("oascore.refusal.line", "OasCore Demo", name, reason).getString();
            check(screen.overlay().statusText().equals(line), "the status line to read " + line + ", not " + screen.overlay().statusText());
        });
    }

    public static List<String> shownKeys(ConfigScreen screen, String modId) {
        return list(screen).children().stream()
            .filter(OptionRow.class::isInstance)
            .map(OptionRow.class::cast)
            .filter(row -> row.modId().equals(modId))
            .map(OptionRow::key)
            .toList();
    }

    public static void checkNothingOverlaps(ClientGameTestContext context, ConfigScreen screen) {
        int checked = context.computeOnClient(client -> {
            OptionList list = list(screen);
            screen.children().stream().filter(ModColumn.class::isInstance).map(ModColumn.class::cast).forEach(column ->
                check(column.getRight() <= list.getX(), "the mod column to end before the list"));
            List<OptionRow> rows = list.children().stream()
                .filter(OptionRow.class::isInstance)
                .map(OptionRow.class::cast)
                .filter(row -> row.getY() >= list.getY() && row.getY() + row.getHeight() <= list.getBottom())
                .toList();
            rows.forEach(ScreenSteps::checkControls);
            return rows.size();
        });
        check(checked > 0, "at least one setting row inside the list");
    }

    public static OptionList list(ConfigScreen screen) {
        return screen.children().stream()
            .filter(OptionList.class::isInstance)
            .map(OptionList.class::cast)
            .findFirst()
            .orElseThrow();
    }

    private static void checkControls(OptionRow row) {
        List<AbstractWidget> controls = row.children().stream().map(AbstractWidget.class::cast).toList();
        for (int index = 0; index < controls.size(); index++) {
            AbstractWidget control = controls.get(index);
            String where = row.key() + " control " + index + " at " + control.getX() + "," + control.getY();
            check(control.getX() >= row.getContentX() && control.getRight() <= row.getContentRight()
                && control.getY() >= row.getY() && control.getBottom() <= row.getY() + row.getHeight(),
                "the " + where + " inside its row");
            controls.subList(0, index).forEach(other -> check(!overlap(control, other), "the " + where + " clear of "
                + "the control at " + other.getX() + "," + other.getY()));
        }
    }

    private static boolean overlap(AbstractWidget first, AbstractWidget second) {
        return first.getX() < second.getRight() && second.getX() < first.getRight()
            && first.getY() < second.getBottom() && second.getY() < first.getBottom();
    }
}
