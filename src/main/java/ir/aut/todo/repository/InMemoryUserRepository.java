package ir.aut.todo.repository;

import ir.aut.todo.model.User;
import ir.aut.todo.model.Username;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

public class InMemoryUserRepository implements UserRepository {

    private final Map<Long, User> users = new TreeMap<>();
    private long lastId;

    @Override
    public long nextId() {
        lastId++;
        return lastId;
    }

    @Override
    public void save(User user) {
        users.put(user.id(), user);
    }

    @Override
    public Optional<User> findByUsername(Username username) {
        return users.values().stream().filter(user -> user.hasUsername(username)).findFirst();
    }
}
