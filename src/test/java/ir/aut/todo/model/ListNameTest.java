package ir.aut.todo.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ListNameTest {

    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    void rejectsBlankValue(String value) {
        assertThrows(DomainException.class, () -> new ListName(value));
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 40})
    void acceptsLengthInsideLimits(int length) {
        String value = "ک".repeat(length);
        assertEquals(value, new ListName(value).value());
    }

    @Test
    void rejectsFortyOneCharacters() {
        assertThrows(DomainException.class, () -> new ListName("ک".repeat(41)));
    }

    @Test
    void checksLengthAfterTrimming() {
        String value = "ک".repeat(40);
        assertEquals(value, new ListName("  " + value + "  ").value());
    }
}
