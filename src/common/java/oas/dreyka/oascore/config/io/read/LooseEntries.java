package oas.dreyka.oascore.config.io.read;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import oas.dreyka.oascore.config.io.LoadReport;

/** Finds the list entries written without quotes, which the JSON parser accepts without a word. */
final class LooseEntries {
    private static final Pattern NUMBER = Pattern.compile("-?(0|[1-9]\\d*)(\\.\\d+)?([eE][+-]?\\d+)?");
    private static final Set<String> WORDS = Set.of("true", "false", "null");
    private static final String SPACE = " \t\r\n";
    private static final String COMMENT_START = "/*";
    private static final String COMMENT_END = "*/";
    private static final int QUOTE_PAIR = 2;
    private static final int ESCAPE_LENGTH = 2;
    private static final String LITERAL_ENDS = "{}[],:;=/\\# \t\f\r\n";

    private final String text;
    private final Deque<Frame> frames = new ArrayDeque<>();
    private final Map<String, String> firstLoose = new LinkedHashMap<>();
    private int at;
    private String lastToken = "";
    private String key = "";

    private LooseEntries(String text) {
        this.text = text;
    }

    static List<LoadReport.Problem> find(String text) {
        LooseEntries scan = new LooseEntries(text);
        scan.scan();
        List<LoadReport.Problem> problems = new ArrayList<>();
        scan.firstLoose.forEach((key, entry) -> problems.add(new LoadReport.Problem(LoadReport.Kind.LOOSE_LIST_ENTRY, key, entry)));
        return problems;
    }

    private void scan() {
        while (at < text.length()) {
            char c = text.charAt(at);
            if (SPACE.indexOf(c) >= 0 || c == ',' || c == ';' || c == '>') {
                at++;
            } else if (c == '#' || text.startsWith("//", at)) {
                at = end(text.indexOf('\n', at));
            } else if (text.startsWith(COMMENT_START, at)) {
                at = end(text.indexOf(COMMENT_END, at + COMMENT_START.length())) + COMMENT_END.length();
            } else if (c == '{' || c == '[') {
                frames.push(new Frame(c, inArray() ? frames.peek().key() : key));
                at++;
            } else if (c == '}' || c == ']') {
                frames.poll();
                at++;
            } else if (c == ':' || c == '=') {
                key = lastToken;
                at++;
            } else {
                token(c);
            }
        }
    }

    private void token(char first) {
        int start = at;
        boolean quoted = first == '"' || first == '\'';
        if (quoted) {
            at = closingQuote(first, at + 1) + 1;
        } else {
            do {
                at++;
            } while (at < text.length() && LITERAL_ENDS.indexOf(text.charAt(at)) < 0);
        }
        at = Math.min(at, text.length());
        String written = text.substring(start, at);
        lastToken = quoted && written.length() >= QUOTE_PAIR ? written.substring(1, written.length() - 1) : written;
        if (inArray() && isLoose(first, written)) {
            firstLoose.putIfAbsent(frames.peek().key(), written);
        }
    }

    private int closingQuote(char quote, int from) {
        int index = from;
        while (index < text.length() && text.charAt(index) != quote) {
            index += text.charAt(index) == '\\' ? ESCAPE_LENGTH : 1;
        }
        return index;
    }

    private static boolean isLoose(char first, String written) {
        if (first == '"') {
            return false;
        }
        return first == '\'' || !WORDS.contains(written) && !NUMBER.matcher(written).matches();
    }

    private boolean inArray() {
        return !frames.isEmpty() && frames.peek().open() == '[';
    }

    private int end(int found) {
        return found < 0 ? text.length() : found;
    }

    private record Frame(char open, String key) {
    }
}
