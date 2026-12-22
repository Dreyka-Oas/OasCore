package oas.dreyka.oascore.client.screen.model;

/** Picks the one message shown under the list. */
public enum StatusLine {
    NONE(""),
    REFUSAL(""),
    LOADING("oascore.screen.loading"),
    NO_ANSWER("oascore.screen.no_answer"),
    NO_MODS("oascore.screen.no_mods"),
    NO_RESULTS("oascore.screen.no_results"),
    DISPLAY_ONLY("oascore.screen.display_only"),
    NO_OASCORE("oascore.screen.no_oascore");

    public static final int ANSWER_TICKS = 200;

    private final String translationKey;

    StatusLine(String translationKey) {
        this.translationKey = translationKey;
    }

    public String translationKey() {
        return translationKey;
    }

    public StatusLine after(int waitedTicks) {
        return this == LOADING && waitedTicks >= ANSWER_TICKS ? NO_ANSWER : this;
    }

    public static StatusLine pick(boolean refused, ScreenModel.State state, boolean searching, boolean nothingShown) {
        if (refused) {
            return REFUSAL;
        }
        if (state == ScreenModel.State.WAITING) {
            return LOADING;
        }
        if (searching && nothingShown) {
            return NO_RESULTS;
        }
        if (state == ScreenModel.State.DISPLAY_ONLY) {
            return DISPLAY_ONLY;
        }
        if (state == ScreenModel.State.NO_OASCORE) {
            return NO_OASCORE;
        }
        return nothingShown ? NO_MODS : NONE;
    }
}
