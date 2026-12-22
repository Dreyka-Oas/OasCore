package oas.dreyka.oascore.client.screen.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import oas.dreyka.oascore.client.screen.model.ScreenModel.State;
import org.junit.jupiter.api.Test;

/** Checks which message wins under the list. */
class StatusLineTest {
    @Test
    void aRefusalWinsOverEverything() {
        assertEquals(StatusLine.REFUSAL, StatusLine.pick(true, State.WAITING, true, true));
    }

    @Test
    void waitingForTheServerSaysSoEvenWithNothingShown() {
        assertEquals(StatusLine.LOADING, StatusLine.pick(false, State.WAITING, false, true));
    }

    @Test
    void aSearchWithNoMatchSaysSo() {
        assertEquals(StatusLine.NO_RESULTS, StatusLine.pick(false, State.SERVER, true, true));
        assertEquals(StatusLine.NO_RESULTS, StatusLine.pick(false, State.DISPLAY_ONLY, true, true));
    }

    @Test
    void aPlayerWithoutRightsLearnsWhereTheRulesWent() {
        assertEquals(StatusLine.DISPLAY_ONLY, StatusLine.pick(false, State.DISPLAY_ONLY, false, false));
        assertEquals(StatusLine.DISPLAY_ONLY, StatusLine.pick(false, State.DISPLAY_ONLY, false, true));
    }

    @Test
    void anEmptyScreenSaysNoModHasSettings() {
        assertEquals(StatusLine.NO_MODS, StatusLine.pick(false, State.LOCAL, false, true));
        assertEquals(StatusLine.NONE, StatusLine.pick(false, State.SERVER, false, false));
    }

    @Test
    void aServerThatNeverAnswersStopsBeingAwaited() {
        assertEquals(StatusLine.LOADING, StatusLine.LOADING.after(StatusLine.ANSWER_TICKS - 1));
        assertEquals(StatusLine.NO_ANSWER, StatusLine.LOADING.after(StatusLine.ANSWER_TICKS));
        assertEquals(StatusLine.NONE, StatusLine.NONE.after(StatusLine.ANSWER_TICKS));
    }

    @Test
    void aServerWithoutOasCoreIsNamedAsSuch() {
        ScreenModel model = ScreenModel.withoutOasCore(List.of(), (modId, key, text, done) -> {
        });

        assertEquals(StatusLine.NO_OASCORE, StatusLine.pick(false, model.state(), false, false));
    }
}
