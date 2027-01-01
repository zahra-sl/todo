package ir.aut.todo.service;

import ir.aut.todo.model.DomainException;
import ir.aut.todo.model.ListName;
import ir.aut.todo.model.TaskList;
import ir.aut.todo.repository.TaskListRepository;
import ir.aut.todo.repository.TaskRepository;
import java.util.List;

public class ListService {

    private final AuthService authService;
    private final TaskListRepository listRepository;
    private final TaskRepository taskRepository;

    public ListService(AuthService authService, TaskListRepository listRepository,
            TaskRepository taskRepository) {
        this.authService = authService;
        this.listRepository = listRepository;
        this.taskRepository = taskRepository;
    }

    public TaskList createList(String rawName) {
        long userId = authService.requireUser().id();
        ListName name = new ListName(rawName);
        if (ownLists().stream().anyMatch(list -> list.hasName(name))) {
            throw new DomainException("فهرستی با این نام دارید");
        }
        TaskList list = new TaskList(listRepository.nextId(), userId, name);
        listRepository.save(list);
        return list;
    }

    public List<ListSummary> viewLists() {
        return ownLists().stream()
                .map(list -> new ListSummary(list, countUndoneTasks(list)))
                .toList();
    }

    public void deleteList(long listId) {
        requireList(listId);
        if (!taskRepository.findByList(listId).isEmpty()) {
            throw new DomainException("این فهرست کار دارد و فقط فهرست خالی حذف می شود");
        }
        listRepository.delete(listId);
    }

    public TaskList requireList(long listId) {
        long userId = authService.requireUser().id();
        return listRepository.findById(listId)
                .filter(list -> list.isOwnedBy(userId))
                .orElseThrow(NotFoundException::new);
    }

    public List<TaskList> ownLists() {
        return listRepository.findByOwner(authService.requireUser().id());
    }

    private long countUndoneTasks(TaskList list) {
        return taskRepository.findByList(list.id()).stream()
                .filter(task -> !task.isDone())
                .count();
    }
}
