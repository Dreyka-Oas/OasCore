package oas.dreyka.oascore.api.option;

import java.util.Objects;

/**
 * One line of a FlagsOption.
 *
 * @param key what the file calls it: an id, or the name of a group
 * @param parent the key of the line it follows while it has no flags of its own, empty for none
 * @param nameKey the translation key of its name, the one of the game for an entity or a block
 * @param category the category of the settings screen it stands in
 */
public record FlagLine(String key, String parent, String nameKey, String category) {
    public FlagLine {
        Objects.requireNonNull(key);
        Objects.requireNonNull(parent);
        Objects.requireNonNull(nameKey);
        Objects.requireNonNull(category);
    }
}
