package oas.dreyka.oascore.config.io.read;

import static java.util.stream.Collectors.counting;
import static java.util.stream.Collectors.groupingBy;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.IntStream;
import oas.dreyka.oascore.config.io.LoadReport;

/** Matches misspelt and former names with options, only when there is no doubt. */
public final class NameRepair {
    private static final int REPAIR_DISTANCE = 2;
    private static final int SUGGESTION_DISTANCE = 4;

    private NameRepair() {
    }

    public static Result resolve(List<String> unknownNames, Set<String> optionKeys, Set<String> writtenExactly,
                                 Map<String, String> formerKeys) {
        List<String> targets = optionKeys.stream().filter(key -> !writtenExactly.contains(key)).sorted().toList();
        Map<String, List<String>> closestByName = new LinkedHashMap<>();
        for (String name : unknownNames) {
            List<String> closest = formerKeys.containsKey(name)
                ? List.of(formerKeys.get(name))
                : closest(name, targets, REPAIR_DISTANCE);
            closestByName.put(name, closest);
        }
        Map<String, Long> claims = closestByName.values().stream()
            .filter(closest -> closest.size() == 1)
            .collect(groupingBy(closest -> closest.get(0), counting()));
        Map<String, String> repaired = new LinkedHashMap<>();
        List<LoadReport.Problem> problems = new ArrayList<>();
        closestByName.forEach((name, closest) -> {
            if (closest.size() == 1 && targets.contains(closest.get(0)) && claims.get(closest.get(0)) == 1) {
                repaired.put(name, closest.get(0));
                problems.add(new LoadReport.Problem(LoadReport.Kind.REPAIRED_KEY, name, closest.get(0)));
            } else if (!closest.isEmpty() && targets.containsAll(closest)) {
                problems.add(new LoadReport.Problem(LoadReport.Kind.AMBIGUOUS_KEY, name, String.join(" or ", closest)));
            } else {
                List<String> suggestion = closest(name, optionKeys.stream().sorted().toList(), SUGGESTION_DISTANCE);
                String closestName = suggestion.isEmpty() ? "" : suggestion.get(0);
                problems.add(new LoadReport.Problem(LoadReport.Kind.UNKNOWN_KEY, name, closestName));
            }
        });
        return new Result(repaired, problems);
    }

    private static List<String> closest(String name, List<String> candidates, int within) {
        Map<String, Integer> distances = new LinkedHashMap<>();
        candidates.forEach(candidate -> distances.put(candidate, distance(name, candidate)));
        int best = distances.values().stream().mapToInt(Integer::intValue).filter(distance -> distance <= within).min().orElse(-1);
        return distances.entrySet().stream()
            .filter(entry -> entry.getValue() == best)
            .map(Map.Entry::getKey)
            .toList();
    }

    static int distance(String first, String second) {
        String a = first.toLowerCase(Locale.ROOT);
        String b = second.toLowerCase(Locale.ROOT);
        int[] previous = IntStream.rangeClosed(0, b.length()).toArray();
        for (int i = 1; i <= a.length(); i++) {
            int[] current = new int[b.length() + 1];
            current[0] = i;
            for (int j = 1; j <= b.length(); j++) {
                int substitution = previous[j - 1] + (a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1);
                current[j] = Math.min(substitution, Math.min(previous[j], current[j - 1]) + 1);
            }
            previous = current;
        }
        return previous[b.length()];
    }

    public record Result(Map<String, String> repaired, List<LoadReport.Problem> problems) {
    }
}
