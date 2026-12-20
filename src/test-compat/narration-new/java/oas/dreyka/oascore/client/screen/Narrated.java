package oas.dreyka.oascore.client.screen;

import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.narration.NarrationThunk;
import net.minecraft.client.gui.narration.NarrationTrigger;

/** What the narrator would say about a widget. */
final class Narrated {
    private Narrated() {
    }

    static String text(AbstractWidget widget, NarratedElementType wanted) {
        StringBuilder said = new StringBuilder();
        widget.updateNarration(new NarrationElementOutput() {
            @Override
            public void add(NarratedElementType type, NarrationThunk<?> thunk) {
                if (type == wanted) {
                    thunk.getText(said::append);
                }
            }

            @Override
            public NarrationElementOutput nest() {
                return this;
            }

            @Override
            public NarrationTrigger narrationTrigger() {
                return NarrationTrigger.values()[0];
            }
        });
        return said.toString();
    }
}
