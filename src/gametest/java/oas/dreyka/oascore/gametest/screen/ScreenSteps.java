package oas.dreyka.oascore.gametest.screen;

import com.mojang.blaze3d.platform.InputConstants;
import oas.dreyka.oascore.client.game.GameScreens;
import oas.dreyka.oascore.demo.DemoOptions;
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
import oas.dreyka.oascore.client.screen.model.ScreenModel;
import oas.dreyka.oascore.client.screen.row.OptionRow;
import oas.dreyka.oascore.client.screen.widget.CommitBox;
import oas.dreyka.oascore.client.screen.widget.NumberSlider;

/** Steps shared by the tests of the settings screen: wait, open, check. */
public final class ScreenSteps {
    private ScreenSteps() {
    }

    /** Clicks the first button of the row, then waits for its popup, named by what. */
    public static void openPopup(ClientGameTestContext context, ConfigScreen screen, OptionRow row, String what) {
        TestScreens.clickAt(context, context.computeOnClient(client -> TestScreens.center(row.widgets().getFirst())));
        await(context, what, client -> screen.overlay().showsPopup());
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
                list(screen).scrollToTop(row);
            }
        });
    }

    public static OptionRow scrollToRow(ClientGameTestContext context, ConfigScreen screen, String key, String category) {
        return reveal(context, screen, key, row -> list(screen).scrollTo(DemoOptions.MOD_ID, category));
    }

    private static OptionRow reveal(ClientGameTestContext context, ConfigScreen screen, String key,
                                    Consumer<OptionRow> scroll) {
        await(context, key + " shows with the server's rules", client -> GameScreens.current() == screen
            && screen.model().state() == ScreenModel.State.SERVER && list(screen).row(DemoOptions.MOD_ID, key).isPresent());
        context.runOnClient(client -> scroll.accept(list(screen).row(DemoOptions.MOD_ID, key).orElseThrow()));
        context.waitTick();
        await(context, key + " to be scrolled into view and drawn", client -> list(screen).row(DemoOptions.MOD_ID, key)
            .filter(row -> isDrawnInside(row, list(screen))).isPresent());
        return context.computeOnClient(client -> list(screen).row(DemoOptions.MOD_ID, key).orElseThrow());
    }

    private static boolean isDrawnInside(OptionRow row, OptionList list) {
        List<AbstractWidget> controls = row.widgets().stream().map(AbstractWidget.class::cast).toList();
        return row.y() >= list.getY() && row.y() + row.height() <= list.getBottom() && !controls.isEmpty()
            && controls.stream().allMatch(control -> control.getY() >= row.y()
                && control.getBottom() <= row.y() + row.height() && control.getX() > 0);
    }

    public static void focus(ClientGameTestContext context, ConfigScreen screen, GuiEventListener control) {
        context.runOnClient(client -> ComponentPath.path(screen,
            ComponentPath.path(list(screen), ComponentPath.leaf(control))).applyFocus(true));
    }

    public static CommitBox openBox(ClientGameTestContext context, ConfigScreen screen, OptionRow row) {
        CommitBox box = row.valueBox().orElseThrow();
        GuiEventListener control = context.computeOnClient(client -> row.widgets().getFirst());
        focus(context, screen, control);
        if (control instanceof NumberSlider) {
            context.getInput().pressKey(InputConstants.KEY_RETURN);
            await(context, row.key() + " to swap its slider for the box", client -> row.widgets().getFirst() == box);
        }
        check(context.computeOnClient(client -> box.isFocused()), "the box of " + row.key() + " focused");
        return box;
    }

    public static void refuse(ClientGameTestContext context, ConfigScreen screen, String key, String text) {
        OptionRow row = readyRow(context, screen, key);
        CommitBox box = openBox(context, screen, row);
        context.runOnClient(client -> box.setValue(""));
        context.getInput().typeChars(text);
        context.getInput().pressKey(InputConstants.KEY_RETURN);
        await(context, "the server refuses " + text + " for " + key, client -> screen.overlay().showsRefusal());
        context.runOnClient(client -> {
            check(box.isRefused(), "the box of " + key + " marked refused");
            Component reason = Component.translatable("oascore.refusal.out_of_bounds", "8", "256");
            Component name = Component.translatable(DemoOptions.MOD_ID + ".config." + key);
            String line = Component.translatable("oascore.refusal.line", "OasCore Demo", name, reason).getString();
            check(screen.overlay().statusText().equals(line), "the status line to read " + line + ", not " + screen.overlay().statusText());
        });
    }

    public static OptionList list(ConfigScreen screen) {
        return screen.children().stream()
            .filter(OptionList.class::isInstance)
            .map(OptionList.class::cast)
            .findFirst()
            .orElseThrow();
    }
}
