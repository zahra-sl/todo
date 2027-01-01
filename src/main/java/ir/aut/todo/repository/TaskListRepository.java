package ir.aut.todo.repository;

import ir.aut.todo.model.TaskList;
import java.util.List;
import java.util.Optional;

public interface TaskListRepository {

    long nextId();

    void save(TaskList list);

    Optional<TaskList> findById(long id);

    List<TaskList> findByOwner(long ownerId);

    void delete(long id);
}
