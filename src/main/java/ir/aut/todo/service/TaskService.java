package ir.aut.todo.service;

import ir.aut.todo.model.Deadline;
import ir.aut.todo.model.Priority;
import ir.aut.todo.model.Task;
import ir.aut.todo.model.TaskDoneException;
import ir.aut.todo.model.TaskList;
import ir.aut.todo.model.TaskStatus;
import ir.aut.todo.model.TaskTitle;
import ir.aut.todo.repository.TaskRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

public class TaskService {

    private final ListService listService;
    private final TaskRepository taskRepository;
    private final Clock clock;

    public TaskService(ListService listService, TaskRepository taskRepository, Clock clock) {
        this.listService = listService;
        this.taskRepository = taskRepository;
        this.clock = clock;
    }

    public Task createTask(long listId, String rawTitle, Priority priority,
            Optional<LocalDate> deadlineDate) {
        listService.requireList(listId);
        TaskTitle title = new TaskTitle(rawTitle);
        Optional<Deadline> deadline = deadlineDate.map(date -> Deadline.of(date, today()));
        Task task = new Task(taskRepository.nextId(), listId, title, priority, deadline);
        taskRepository.save(task);
        return task;
    }

    public List<Task> viewTasks(long listId) {
        listService.requireList(listId);
        return taskRepository.findByList(listId);
    }

    public Task requireTask(long taskId) {
        List<TaskList> ownLists = listService.ownLists();
        return taskRepository.findById(taskId)
                .filter(task -> ownLists.stream().anyMatch(list -> task.belongsTo(list.id())))
                .orElseThrow(NotFoundException::new);
    }

    public Task requireEditableTask(long taskId) {
        Task task = requireTask(taskId);
        if (task.isDone()) {
            throw new TaskDoneException();
        }
        return task;
    }

    public void editTask(long taskId, TaskChanges changes) {
        Task task = requireEditableTask(taskId);
        TaskTitle title = changes.title().map(TaskTitle::new).orElse(task.title());
        Priority priority = changes.priority().orElse(task.priority());
        task.edit(title, priority, changedDeadline(task, changes));
        taskRepository.save(task);
    }

    public void changeStatus(long taskId, TaskStatus newStatus) {
        Task task = requireTask(taskId);
        task.changeStatus(newStatus);
        taskRepository.save(task);
    }

    public void deleteTask(long taskId) {
        requireTask(taskId);
        taskRepository.delete(taskId);
    }

    public List<OverdueTask> viewOverdueTasks() {
        return listService.ownLists().stream()
                .flatMap(this::findOverdueTasks)
                .sorted(Comparator.comparing(this::deadlineDate).thenComparing(this::taskId))
                .toList();
    }

    private Stream<OverdueTask> findOverdueTasks(TaskList list) {
        return taskRepository.findByList(list.id()).stream()
                .filter(task -> task.isOverdue(today()))
                .map(task -> new OverdueTask(task, list.name()));
    }

    private LocalDate deadlineDate(OverdueTask overdueTask) {
        return overdueTask.task().deadline().orElseThrow().date();
    }

    private long taskId(OverdueTask overdueTask) {
        return overdueTask.task().id();
    }

    private Optional<Deadline> changedDeadline(Task task, TaskChanges changes) {
        if (changes.removesDeadline()) {
            return Optional.empty();
        }
        return changes.deadline()
                .map(date -> Deadline.of(date, today()))
                .or(task::deadline);
    }

    private LocalDate today() {
        return LocalDate.now(clock);
    }
}
