package oas.dreyka.oascore.client.screen.widget.popup;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;
import oas.dreyka.oascore.client.screen.model.list.ListEdit;

/** The list option a popup edits: where it lives, its rules, its entries now and how a new list is sent. */
public record ListSource(String modId, String key, ListEdit edit, Supplier<List<String>> entries, Consumer<String> submit) {
}
