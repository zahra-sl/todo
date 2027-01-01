package ir.aut.todo.repository;

import ir.aut.todo.model.User;
import ir.aut.todo.model.Username;
import java.util.Optional;

public interface UserRepository {

    long nextId();

    void save(User user);

    Optional<User> findByUsername(Username username);
}
