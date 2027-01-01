package ir.aut.todo.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class TaskTitleTest {

    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    void rejectsBlankValue(String value) {
        assertThrows(DomainException.class, () -> new TaskTitle(value));
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 80})
    void acceptsLengthInsideLimits(int length) {
        String value = "ک".repeat(length);
        assertEquals(value, new TaskTitle(value).value());
    }

    @Test
    void rejectsEightyOneCharacters() {
        assertThrows(DomainException.class, () -> new TaskTitle("ک".repeat(81)));
    }

    @Test
    void checksLengthAfterTrimming() {
        String value = "ک".repeat(80);
        assertEquals(value, new TaskTitle("  " + value + "  ").value());
    }
}
