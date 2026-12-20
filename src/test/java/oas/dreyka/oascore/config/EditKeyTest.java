package oas.dreyka.oascore.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class EditKeyTest {
    @Test
    void aKeyWithoutALineAimsAtTheWholeOption() {
        assertEquals(new EditKey("enabled", ""), EditKey.of("enabled"));
    }

    @Test
    void aLineKeepsTheSlashesOfItsOwnId() {
        assertEquals(new EditKey("rules", "mod:big/zombie"), EditKey.of(EditKey.of("rules", "mod:big/zombie")));
    }
}
