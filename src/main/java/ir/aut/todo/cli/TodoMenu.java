package ir.aut.todo.cli;

import ir.aut.todo.model.DomainException;
import ir.aut.todo.model.Priority;
import ir.aut.todo.model.Task;
import ir.aut.todo.model.TaskList;
import ir.aut.todo.model.TaskStatus;
import ir.aut.todo.service.AuthService;
import ir.aut.todo.service.ListService;
import ir.aut.todo.service.ListSummary;
import ir.aut.todo.service.OverdueTask;
import ir.aut.todo.service.TaskChanges;
import ir.aut.todo.service.TaskService;
import java.io.PrintStream;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.Scanner;

public class TodoMenu {

    private static final int INVALID_CHOICE = -1;
    private static final String REMOVE_DEADLINE = "-";
    private static final String CONFIRM = "1";

    private final AuthService authService;
    private final ListService listService;
    private final TaskService taskService;
    private final Scanner input;
    private final PrintStream output;
    private boolean running = true;

    public TodoMenu(AuthService authService, ListService listService, TaskService taskService,
            Scanner input, PrintStream output) {
        this.authService = authService;
        this.listService = listService;
        this.taskService = taskService;
        this.input = input;
        this.output = output;
    }

    public void run() {
        output.println("برنامه مدیریت کارها");
        try {
            while (running) {
                showOptions();
                handle(readChoice());
            }
        } catch (NoSuchElementException e) {
            output.println();
        }
        output.println("پایان برنامه");
    }

    private void showOptions() {
        output.println();
        output.println("کاربر فعلی: " + currentUsername());
        output.println("1. ثبت نام");
        output.println("2. ورود");
        output.println("3. خروج از حساب");
        output.println("4. ایجاد فهرست");
        output.println("5. مشاهده فهرست ها");
        output.println("6. حذف فهرست");
        output.println("7. ایجاد کار");
        output.println("8. مشاهده کارهای یک فهرست");
        output.println("9. ویرایش کار");
        output.println("10. تغییر وضعیت کار");
        output.println("11. حذف کار");
        output.println("12. مشاهده کارهای عقب افتاده");
        output.println("0. پایان");
    }

    private String currentUsername() {
        return authService.currentUser()
                .map(user -> user.username().value())
                .orElse("مهمان");
    }

    private int readChoice() {
        try {
            return Integer.parseInt(ask("شماره گزینه: ").strip());
        } catch (NumberFormatException e) {
            return INVALID_CHOICE;
        }
    }

    private void handle(int choice) {
        try {
            switch (choice) {
                case 1 -> register();
                case 2 -> login();
                case 3 -> logout();
                case 4 -> createList();
                case 5 -> viewLists();
                case 6 -> deleteList();
                case 7 -> createTask();
                case 8 -> viewTasks();
                case 9 -> editTask();
                case 10 -> changeStatus();
                case 11 -> deleteTask();
                case 12 -> viewOverdueTasks();
                case 0 -> running = false;
                default -> output.println("گزینه نامعتبر است");
            }
        } catch (DomainException e) {
            output.println(e.getMessage());
        }
    }

    private void register() {
        String username = ask("نام کاربری: ");
        String password = ask("گذرواژه: ");
        authService.register(username, password);
        output.println("ثبت نام انجام شد");
    }

    private void login() {
        String username = ask("نام کاربری: ");
        String password = ask("گذرواژه: ");
        authService.login(username, password);
        output.println("ورود انجام شد");
    }

    private void logout() {
        authService.logout();
        output.println("خروج انجام شد");
    }

    private void createList() {
        authService.requireUser();
        TaskList list = listService.createList(ask("نام فهرست: "));
        output.println("فهرست با شناسه " + list.id() + " ایجاد شد");
    }

    private void viewLists() {
        List<ListSummary> summaries = listService.viewLists();
        if (summaries.isEmpty()) {
            output.println("هنوز فهرستی ندارید");
        }
        for (ListSummary summary : summaries) {
            output.println("شناسه: " + summary.list().id()
                    + " | نام: " + summary.list().name().value()
                    + " | انجام نشده: " + summary.undoneCount());
        }
    }

    private void deleteList() {
        authService.requireUser();
        listService.deleteList(askId("شناسه فهرست: "));
        output.println("فهرست حذف شد");
    }

    private void createTask() {
        authService.requireUser();
        long listId = askId("شناسه فهرست: ");
        String title = ask("عنوان کار: ");
        Priority priority = parsePriority(ask("اولویت (1 کم، 2 متوسط، 3 زیاد): ").strip());
        Optional<LocalDate> deadline = parseDeadline(
                ask("مهلت به شکل yyyy-MM-dd (خالی برای بدون مهلت): ").strip());
        Task task = taskService.createTask(listId, title, priority, deadline);
        output.println("کار با شناسه " + task.id() + " ایجاد شد");
    }

    private void viewTasks() {
        authService.requireUser();
        List<Task> tasks = taskService.viewTasks(askId("شناسه فهرست: "));
        if (tasks.isEmpty()) {
            output.println("این فهرست کاری ندارد");
        }
        tasks.forEach(task -> output.println(describe(task)));
    }

    private void editTask() {
        authService.requireUser();
        Task task = taskService.requireEditableTask(askId("شناسه کار: "));
        output.println(describe(task));
        output.println("برای نگه داشتن مقدار قبلی فقط Enter بزنید");
        taskService.editTask(task.id(), askChanges());
        output.println("کار ویرایش شد");
    }

    private TaskChanges askChanges() {
        String title = ask("عنوان تازه: ");
        String priority = ask("اولویت تازه (1 کم، 2 متوسط، 3 زیاد): ").strip();
        String deadline = ask("مهلت تازه به شکل yyyy-MM-dd (- برای حذف مهلت): ").strip();
        boolean removesDeadline = deadline.equals(REMOVE_DEADLINE);
        return new TaskChanges(
                title.isEmpty() ? Optional.empty() : Optional.of(title),
                priority.isEmpty() ? Optional.empty() : Optional.of(parsePriority(priority)),
                removesDeadline ? Optional.empty() : parseDeadline(deadline),
                removesDeadline);
    }

    private void changeStatus() {
        authService.requireUser();
        long taskId = askId("شناسه کار: ");
        taskService.changeStatus(taskId, askStatus());
        output.println("وضعیت کار تغییر کرد");
    }

    private void deleteTask() {
        authService.requireUser();
        Task task = taskService.requireTask(askId("شناسه کار: "));
        output.println(describe(task));
        if (ask("این کار حذف شود؟ (1 بله، 2 خیر): ").strip().equals(CONFIRM)) {
            taskService.deleteTask(task.id());
            output.println("کار حذف شد");
        } else {
            output.println("حذف لغو شد و کار باقی ماند");
        }
    }

    private void viewOverdueTasks() {
        List<OverdueTask> overdueTasks = taskService.viewOverdueTasks();
        if (overdueTasks.isEmpty()) {
            output.println("کار عقب افتاده ای ندارید");
        }
        for (OverdueTask overdueTask : overdueTasks) {
            output.println("فهرست: " + overdueTask.listName().value()
                    + " | " + describe(overdueTask.task()));
        }
    }

    private String describe(Task task) {
        return "شناسه: " + task.id()
                + " | عنوان: " + task.title().value()
                + " | اولویت: " + describe(task.priority())
                + " | مهلت: " + describeDeadline(task)
                + " | وضعیت: " + describe(task.status());
    }

    private String describe(Priority priority) {
        return switch (priority) {
            case LOW -> "کم";
            case MEDIUM -> "متوسط";
            case HIGH -> "زیاد";
        };
    }

    private String describe(TaskStatus status) {
        return switch (status) {
            case UNDONE -> "انجام نشده";
            case DONE -> "انجام شده";
        };
    }

    private String describeDeadline(Task task) {
        return task.deadline()
                .map(deadline -> deadline.date().toString())
                .orElse("بدون مهلت");
    }

    private TaskStatus askStatus() {
        return switch (ask("وضعیت تازه (1 انجام نشده، 2 انجام شده): ").strip()) {
            case "1" -> TaskStatus.UNDONE;
            case "2" -> TaskStatus.DONE;
            default -> throw new DomainException("وضعیت نامعتبر است");
        };
    }

    private Priority parsePriority(String text) {
        return switch (text) {
            case "1" -> Priority.LOW;
            case "2" -> Priority.MEDIUM;
            case "3" -> Priority.HIGH;
            default -> throw new DomainException("اولویت نامعتبر است");
        };
    }

    private Optional<LocalDate> parseDeadline(String text) {
        return text.isEmpty() ? Optional.empty() : Optional.of(parseDate(text));
    }

    private LocalDate parseDate(String text) {
        try {
            return LocalDate.parse(text);
        } catch (DateTimeParseException e) {
            throw new DomainException("تاریخ نامعتبر است");
        }
    }

    private long askId(String prompt) {
        try {
            return Long.parseLong(ask(prompt).strip());
        } catch (NumberFormatException e) {
            throw new DomainException("شناسه باید عدد باشد");
        }
    }

    private String ask(String prompt) {
        output.print(prompt);
        output.flush();
        return input.nextLine();
    }
}
