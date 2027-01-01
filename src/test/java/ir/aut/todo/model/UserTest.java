package ir.aut.todo.model;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class UserTest {

    private final User user = new User(1, new Username("ali"), new PasswordHash("salt", "hash"));

    @Test
    void recognizesItsUsername() {
        assertTrue(user.hasUsername(new Username(" ali ")));
        assertFalse(user.hasUsername(new Username("sara")));
    }
}
