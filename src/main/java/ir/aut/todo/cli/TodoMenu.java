package ir.aut.todo.cli;

import ir.aut.todo.model.DomainException;
import ir.aut.todo.model.Priority;
import ir.aut.todo.model.Task;
import ir.aut.todo.model.TaskList;
import ir.aut.todo.model.TaskStatus;
import ir.aut.todo.service.AuthService;
import ir.aut.todo.service.ListService;
import ir.aut.todo.service.ListSummary;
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
        Priority priority = askPriority();
        Optional<LocalDate> deadline = askDeadline();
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

    private Priority askPriority() {
        return switch (ask("اولویت (1 کم، 2 متوسط، 3 زیاد): ").strip()) {
            case "1" -> Priority.LOW;
            case "2" -> Priority.MEDIUM;
            case "3" -> Priority.HIGH;
            default -> throw new DomainException("اولویت نامعتبر است");
        };
    }

    private Optional<LocalDate> askDeadline() {
        String text = ask("مهلت به شکل yyyy-MM-dd (خالی برای بدون مهلت): ").strip();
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
