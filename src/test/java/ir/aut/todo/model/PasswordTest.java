package ir.aut.todo.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class PasswordTest {

    @ParameterizedTest
    @ValueSource(strings = {"", "         ", "1234567"})
    void rejectsBlankOrShortValue(String value) {
        assertThrows(DomainException.class, () -> new Password(value));
    }

    @Test
    void acceptsEightCharacters() {
        assertEquals("12345678", new Password("12345678").value());
    }

    @Test
    void keepsOuterSpaces() {
        assertEquals(" 123456 ", new Password(" 123456 ").value());
    }
}
