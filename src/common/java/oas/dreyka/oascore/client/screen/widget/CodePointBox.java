package oas.dreyka.oascore.client.screen.widget;

import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import oas.dreyka.oascore.client.view.ViewBox;
import oas.dreyka.oascore.config.InputForms;

/** A text box that counts whole characters, as the options do, where the game counts halves of some. */
public class CodePointBox extends ViewBox {
    private static final int COLOR_CODE = 167;
    private static final int DELETE = 0x7F;
    private static final int MOST_UNITS_PER_LETTER = 2;

    private int maxLength;

    public CodePointBox(Font font, int width, int height, Component name) {
        super(font, width, height, name);
    }

    @Override
    public void setMaxLength(int maxLength) {
        this.maxLength = maxLength;
        super.setMaxLength(maxLength > Integer.MAX_VALUE / MOST_UNITS_PER_LETTER ? Integer.MAX_VALUE : maxLength * MOST_UNITS_PER_LETTER);
        if (InputForms.length(getValue()) > maxLength) {
            super.setValue(cut(getValue(), maxLength));
        }
    }

    @Override
    public void setValue(String text) {
        super.setValue(cut(text, maxLength));
    }

    @Override
    public void insertText(String text) {
        int room = maxLength - InputForms.length(getValue()) + InputForms.length(getHighlighted());
        if (room > 0) {
            super.insertText(cut(typeable(text), room));
        }
    }

    /** The characters the game lets in a text: no line break, no colour code. */
    private static String typeable(String text) {
        return text.codePoints().filter(letter -> letter >= ' ' && letter != DELETE && letter != COLOR_CODE)
            .collect(StringBuilder::new, StringBuilder::appendCodePoint, StringBuilder::append).toString();
    }

    private static String cut(String text, int length) {
        return InputForms.length(text) > length ? text.substring(0, text.offsetByCodePoints(0, length)) : text;
    }
}
