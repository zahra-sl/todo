package ir.aut.todo.service;

import ir.aut.todo.model.Deadline;
import ir.aut.todo.model.Priority;
import ir.aut.todo.model.Task;
import ir.aut.todo.model.TaskTitle;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class TaskService {

    private final ListService listService;
    private final List<Task> tasks;
    private final Clock clock;
    private long nextTaskId = 1;

    public TaskService(ListService listService, List<Task> tasks, Clock clock) {
        this.listService = listService;
        this.tasks = tasks;
        this.clock = clock;
    }

    public Task createTask(long listId, String rawTitle, Priority priority,
            Optional<LocalDate> deadlineDate) {
        listService.requireList(listId);
        TaskTitle title = new TaskTitle(rawTitle);
        Optional<Deadline> deadline = deadlineDate.map(date -> Deadline.of(date, today()));
        Task task = new Task(nextTaskId, listId, title, priority, deadline);
        tasks.add(task);
        nextTaskId++;
        return task;
    }

    public List<Task> viewTasks(long listId) {
        listService.requireList(listId);
        return tasks.stream().filter(task -> task.belongsTo(listId)).toList();
    }

    private LocalDate today() {
        return LocalDate.now(clock);
    }
}
