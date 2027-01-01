package ir.aut.todo.cli;

import ir.aut.todo.model.Priority;
import ir.aut.todo.model.Task;
import ir.aut.todo.model.TaskStatus;
import ir.aut.todo.service.ListSummary;
import ir.aut.todo.service.OverdueTask;

public class TextFormatter {

    public String format(ListSummary summary) {
        return "شناسه: " + summary.list().id()
                + " | نام: " + summary.list().name().value()
                + " | انجام نشده: " + summary.undoneCount();
    }

    public String format(OverdueTask overdueTask) {
        return "فهرست: " + overdueTask.listName().value()
                + " | " + format(overdueTask.task());
    }

    public String format(Task task) {
        return "شناسه: " + task.id()
                + " | عنوان: " + task.title().value()
                + " | اولویت: " + format(task.priority())
                + " | مهلت: " + formatDeadline(task)
                + " | وضعیت: " + format(task.status());
    }

    private String format(Priority priority) {
        return switch (priority) {
            case LOW -> "کم";
            case MEDIUM -> "متوسط";
            case HIGH -> "زیاد";
        };
    }

    private String format(TaskStatus status) {
        return switch (status) {
            case UNDONE -> "انجام نشده";
            case DONE -> "انجام شده";
        };
    }

    private String formatDeadline(Task task) {
        return task.deadline()
                .map(deadline -> deadline.date().toString())
                .orElse("بدون مهلت");
    }
}
