package oas.dreyka.oascore.client.entry;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.suggestion.Suggestion;
import com.mojang.brigadier.tree.ArgumentCommandNode;
import java.io.IOException;
import java.nio.file.Path;
import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import oas.dreyka.oascore.api.TestOptions;
import oas.dreyka.oascore.config.ConfigRegistry;
import oas.dreyka.oascore.config.fixture.TestTexts;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Checks how the chat command reads and completes the name of a mod. */
class OasCommandTest {
    @TempDir
    Path oasRoot;

    @Test
    void theGameCompletesEachModWithoutSuggestionsOfOurs() throws IOException {
        try (ConfigRegistry registry = new ConfigRegistry(oasRoot, true, Clock.systemUTC(), TestTexts.NONE)) {
            for (String modId : List.of("first_mod", "second_mod")) {
                TestOptions.wrap(registry.define(modId)).local("machine").integer("cpuThreads", 2, 1, 64);
                registry.register(modId);
            }
            CommandDispatcher<Object> dispatcher = new CommandDispatcher<>();
            dispatcher.register(OasCommand.tree(registry, (source, error) -> { }));

            assertEquals(List.of("first_mod", "second_mod"), completed(dispatcher, "oas "));
            assertEquals(List.of("second_mod"), completed(dispatcher, "oas se"));
            dispatcher.getRoot().getChild("oas").getChildren().stream().filter(ArgumentCommandNode.class::isInstance)
                .forEach(node -> assertNull(((ArgumentCommandNode<?, ?>) node).getCustomSuggestions()));
        }
    }

    @Test
    void theNameOfAModIsReadInOneWayOnly() throws IOException {
        try (ConfigRegistry registry = new ConfigRegistry(oasRoot, true, Clock.systemUTC(), TestTexts.NONE)) {
            TestOptions.wrap(registry.define("first_mod")).local("machine").integer("cpuThreads", 2, 1, 64);
            registry.register("first_mod");
            CommandDispatcher<Object> dispatcher = new CommandDispatcher<>();
            dispatcher.register(OasCommand.tree(registry, (source, error) -> { }));

            List<String> ambiguities = new ArrayList<>();
            dispatcher.findAmbiguities((parent, child, sibling, inputs) -> ambiguities.addAll(inputs));
            assertEquals(List.of(), ambiguities);
            assertEquals(0, dispatcher.parse("oas nothing_here", new Object()).getExceptions().size());
        }
    }

    private static List<String> completed(CommandDispatcher<Object> dispatcher, String typed) {
        return dispatcher.getCompletionSuggestions(dispatcher.parse(typed, new Object())).join()
            .getList().stream().map(Suggestion::getText).toList();
    }
}
