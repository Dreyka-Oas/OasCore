package oas.dreyka.oascore.client.screen.model;

import java.util.List;

/** The list as last sent, shown and built on until every edit sent has its answer. */
public final class PendingEntries {
    private List<String> latest = List.of();
    private int waiting;

    public List<String> shown(List<String> confirmed) {
        return waiting > 0 ? latest : confirmed;
    }

    public void sent(String json) {
        latest = ListEdit.entries(json);
        waiting++;
    }

    public void answered() {
        waiting = Math.max(waiting - 1, 0);
    }
}
