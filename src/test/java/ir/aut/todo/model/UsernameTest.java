package ir.aut.todo.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class UsernameTest {

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "   "})
    void rejectsBlankValue(String value) {
        assertThrows(DomainException.class, () -> new Username(value));
    }

    @Test
    void trimsOuterSpaces() {
        assertEquals("زهرا", new Username("  زهرا  ").value());
    }

    @Test
    void isEqualAfterTrimming() {
        assertEquals(new Username("ali"), new Username(" ali "));
    }

    @Test
    void isCaseSensitive() {
        assertNotEquals(new Username("ali"), new Username("Ali"));
    }
}
