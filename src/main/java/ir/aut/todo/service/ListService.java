package ir.aut.todo.service;

import ir.aut.todo.model.DomainException;
import ir.aut.todo.model.ListName;
import ir.aut.todo.model.Task;
import ir.aut.todo.model.TaskList;
import java.util.ArrayList;
import java.util.List;

public class ListService {

    private final AuthService authService;
    private final List<Task> tasks;
    private final List<TaskList> lists = new ArrayList<>();
    private long nextListId = 1;

    public ListService(AuthService authService, List<Task> tasks) {
        this.authService = authService;
        this.tasks = tasks;
    }

    public TaskList createList(String rawName) {
        long userId = authService.requireUser().id();
        ListName name = new ListName(rawName);
        if (findOwnedBy(userId).stream().anyMatch(list -> list.hasName(name))) {
            throw new DomainException("فهرستی با این نام دارید");
        }
        TaskList list = new TaskList(nextListId, userId, name);
        lists.add(list);
        nextListId++;
        return list;
    }

    public List<ListSummary> viewLists() {
        long userId = authService.requireUser().id();
        return findOwnedBy(userId).stream()
                .map(list -> new ListSummary(list, countUndoneTasks(list)))
                .toList();
    }

    public void deleteList(long listId) {
        TaskList list = requireList(listId);
        if (tasks.stream().anyMatch(task -> task.belongsTo(listId))) {
            throw new DomainException("این فهرست کار دارد و فقط فهرست خالی حذف می شود");
        }
        lists.remove(list);
    }

    public TaskList requireList(long listId) {
        long userId = authService.requireUser().id();
        return findOwnedBy(userId).stream()
                .filter(list -> list.id() == listId)
                .findFirst()
                .orElseThrow(NotFoundException::new);
    }

    private List<TaskList> findOwnedBy(long userId) {
        return lists.stream().filter(list -> list.isOwnedBy(userId)).toList();
    }

    private long countUndoneTasks(TaskList list) {
        return tasks.stream()
                .filter(task -> task.belongsTo(list.id()) && !task.isDone())
                .count();
    }
}
