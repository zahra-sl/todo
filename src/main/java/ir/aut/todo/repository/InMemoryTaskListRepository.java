package ir.aut.todo.repository;

import ir.aut.todo.model.TaskList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

public class InMemoryTaskListRepository implements TaskListRepository {

    private final Map<Long, TaskList> lists = new TreeMap<>();
    private long lastId;

    @Override
    public long nextId() {
        lastId++;
        return lastId;
    }

    @Override
    public void save(TaskList list) {
        lists.put(list.id(), list);
    }

    @Override
    public Optional<TaskList> findById(long id) {
        return Optional.ofNullable(lists.get(id));
    }

    @Override
    public List<TaskList> findByOwner(long ownerId) {
        return lists.values().stream().filter(list -> list.isOwnedBy(ownerId)).toList();
    }

    @Override
    public void delete(long id) {
        lists.remove(id);
    }
}
