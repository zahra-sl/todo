package ir.aut.todo.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ir.aut.todo.model.Password;
import ir.aut.todo.model.PasswordHash;
import org.junit.jupiter.api.Test;

class Pbkdf2PasswordHasherTest {

    private static final Password PASSWORD = new Password("گذرواژه من");

    private final PasswordHasher hasher = new Pbkdf2PasswordHasher();

    @Test
    void matchesOnlyTheSamePassword() {
        PasswordHash passwordHash = hasher.hash(PASSWORD);
        assertTrue(hasher.matches(PASSWORD.value(), passwordHash));
        assertFalse(hasher.matches("گذرواژه تو", passwordHash));
        assertFalse(hasher.matches("", passwordHash));
    }

    @Test
    void doesNotKeepTheRawPassword() {
        assertFalse(hasher.hash(PASSWORD).toString().contains(PASSWORD.value()));
    }

    @Test
    void usesNewSaltForEveryHash() {
        PasswordHash first = hasher.hash(PASSWORD);
        PasswordHash second = hasher.hash(PASSWORD);
        assertNotEquals(first.salt(), second.salt());
        assertNotEquals(first.hash(), second.hash());
    }
}
