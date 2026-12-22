package oas.dreyka.oascore.client.screen.model.list;

import java.util.List;
import java.util.NavigableMap;
import java.util.TreeMap;

/** The lists sent and not answered yet, so a second edit builds on the first. */
public final class PendingEntries {
    private final NavigableMap<Long, List<String>> waiting = new TreeMap<>();
    private long nextRequest;

    public List<String> shown(List<String> confirmed) {
        return waiting.isEmpty() ? confirmed : waiting.lastEntry().getValue();
    }

    public long sent(String json) {
        long request = nextRequest++;
        waiting.put(request, ListEdit.entries(json));
        return request;
    }

    public void answered(long request) {
        waiting.remove(request);
    }
}
