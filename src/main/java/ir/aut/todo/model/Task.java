package ir.aut.todo.model;

import java.time.LocalDate;
import java.util.Optional;

public class Task {

    private final long id;
    private final long listId;
    private TaskTitle title;
    private Priority priority;
    private Optional<Deadline> deadline;
    private TaskStatus status;

    public Task(long id, long listId, TaskTitle title, Priority priority,
            Optional<Deadline> deadline) {
        this.id = id;
        this.listId = listId;
        this.title = title;
        this.priority = priority;
        this.deadline = deadline;
        this.status = TaskStatus.UNDONE;
    }

    public long id() {
        return id;
    }

    public long listId() {
        return listId;
    }

    public TaskTitle title() {
        return title;
    }

    public Priority priority() {
        return priority;
    }

    public Optional<Deadline> deadline() {
        return deadline;
    }

    public TaskStatus status() {
        return status;
    }

    public boolean belongsTo(long listId) {
        return this.listId == listId;
    }

    public void edit(TaskTitle title, Priority priority, Optional<Deadline> deadline) {
        if (isDone()) {
            throw new DomainException("فقط کار انجام نشده قابل ویرایش است");
        }
        this.title = title;
        this.priority = priority;
        this.deadline = deadline;
    }

    public void changeStatus(TaskStatus newStatus) {
        if (status == newStatus) {
            throw new DomainException("کار از قبل همین وضعیت را دارد");
        }
        status = newStatus;
    }

    public boolean isDone() {
        return status == TaskStatus.DONE;
    }

    public boolean isOverdue(LocalDate today) {
        return !isDone() && deadline.filter(date -> date.isBefore(today)).isPresent();
    }
}
