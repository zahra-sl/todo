package ir.aut.todo.cli;

import ir.aut.todo.model.Priority;
import ir.aut.todo.model.Task;
import ir.aut.todo.service.AuthService;
import ir.aut.todo.service.OverdueTask;
import ir.aut.todo.service.TaskService;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class TaskCommands implements MenuSection {

    private static final String CONFIRM = "1";

    private final AuthService authService;
    private final TaskService taskService;
    private final UserConsole console;
    private final TaskForm form;
    private final TextFormatter formatter;

    public TaskCommands(AuthService authService, TaskService taskService, UserConsole console,
            TaskForm form, TextFormatter formatter) {
        this.authService = authService;
        this.taskService = taskService;
        this.console = console;
        this.form = form;
        this.formatter = formatter;
    }

    @Override
    public List<MenuOption> options() {
        return List.of(
                new MenuOption(7, "ایجاد کار", this::createTask),
                new MenuOption(8, "مشاهده کارهای یک فهرست", this::viewTasks),
                new MenuOption(9, "ویرایش کار", this::editTask),
                new MenuOption(10, "تغییر وضعیت کار", this::changeStatus),
                new MenuOption(11, "حذف کار", this::deleteTask),
                new MenuOption(12, "مشاهده کارهای عقب افتاده", this::viewOverdueTasks));
    }

    private void createTask() {
        authService.requireUser();
        long listId = console.askId("شناسه فهرست: ");
        String title = console.ask("عنوان کار: ");
        Priority priority = form.askPriority();
        Optional<LocalDate> deadline = form.askDeadline();
        Task task = taskService.createTask(listId, title, priority, deadline);
        console.show("کار با شناسه " + task.id() + " ایجاد شد");
    }

    private void viewTasks() {
        authService.requireUser();
        List<Task> tasks = taskService.viewTasks(console.askId("شناسه فهرست: "));
        if (tasks.isEmpty()) {
            console.show("این فهرست کاری ندارد");
        }
        tasks.forEach(task -> console.show(formatter.format(task)));
    }

    private void editTask() {
        authService.requireUser();
        Task task = taskService.requireEditableTask(console.askId("شناسه کار: "));
        console.show(formatter.format(task));
        console.show("برای نگه داشتن مقدار قبلی فقط Enter بزنید");
        taskService.editTask(task.id(), form.askChanges());
        console.show("کار ویرایش شد");
    }

    private void changeStatus() {
        authService.requireUser();
        long taskId = console.askId("شناسه کار: ");
        taskService.changeStatus(taskId, form.askStatus());
        console.show("وضعیت کار تغییر کرد");
    }

    private void deleteTask() {
        authService.requireUser();
        Task task = taskService.requireTask(console.askId("شناسه کار: "));
        console.show(formatter.format(task));
        if (console.askTrimmed("این کار حذف شود؟ (1 بله، 2 خیر): ").equals(CONFIRM)) {
            taskService.deleteTask(task.id());
            console.show("کار حذف شد");
        } else {
            console.show("حذف لغو شد و کار باقی ماند");
        }
    }

    private void viewOverdueTasks() {
        List<OverdueTask> overdueTasks = taskService.viewOverdueTasks();
        if (overdueTasks.isEmpty()) {
            console.show("کار عقب افتاده ای ندارید");
        }
        overdueTasks.forEach(overdueTask -> console.show(formatter.format(overdueTask)));
    }
}
