package ir.aut.todo.repository;

import ir.aut.todo.model.Task;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

public class InMemoryTaskRepository implements TaskRepository {

    private final Map<Long, Task> tasks = new TreeMap<>();
    private long lastId;

    @Override
    public long nextId() {
        lastId++;
        return lastId;
    }

    @Override
    public void save(Task task) {
        tasks.put(task.id(), task);
    }

    @Override
    public Optional<Task> findById(long id) {
        return Optional.ofNullable(tasks.get(id));
    }

    @Override
    public List<Task> findByList(long listId) {
        return tasks.values().stream().filter(task -> task.belongsTo(listId)).toList();
    }

    @Override
    public void delete(long id) {
        tasks.remove(id);
    }
}
