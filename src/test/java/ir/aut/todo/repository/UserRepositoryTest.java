package ir.aut.todo.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ir.aut.todo.model.PasswordHash;
import ir.aut.todo.model.User;
import ir.aut.todo.model.Username;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class UserRepositoryTest {

    private static final Username ALI = new Username("ali");
    private static final Username SARA = new Username("sara");

    private final UserRepository repository = new InMemoryUserRepository();

    @Test
    void nextIdIsAlwaysGreaterThanEarlierIds() {
        long first = repository.nextId();
        long second = repository.nextId();
        assertTrue(first > 0);
        assertTrue(second > first);
    }

    @Test
    void findByUsernameReturnsTheSavedUser() {
        User ali = user(1, ALI);
        repository.save(ali);
        repository.save(user(2, SARA));
        assertEquals(Optional.of(ali), repository.findByUsername(ALI));
    }

    @Test
    void findByUsernameReturnsEmptyWhenNoUserMatches() {
        repository.save(user(1, ALI));
        assertEquals(Optional.empty(), repository.findByUsername(SARA));
    }

    @Test
    void saveReplacesTheUserWithTheSameId() {
        User replacement = user(1, SARA);
        repository.save(user(1, ALI));
        repository.save(replacement);
        assertEquals(Optional.empty(), repository.findByUsername(ALI));
        assertEquals(Optional.of(replacement), repository.findByUsername(SARA));
    }

    private User user(long id, Username username) {
        return new User(id, username, new PasswordHash("salt", "hash"));
    }
}
