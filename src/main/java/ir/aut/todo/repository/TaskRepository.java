package ir.aut.todo.repository;

import ir.aut.todo.model.Task;
import java.util.List;
import java.util.Optional;

public interface TaskRepository {

    long nextId();

    void save(Task task);

    Optional<Task> findById(long id);

    List<Task> findByList(long listId);

    void delete(long id);
}
