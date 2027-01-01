package ir.aut.todo.cli;

import ir.aut.todo.model.DomainException;
import ir.aut.todo.model.TaskList;
import ir.aut.todo.service.AuthService;
import ir.aut.todo.service.ListService;
import ir.aut.todo.service.ListSummary;
import java.io.PrintStream;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class TodoMenu {

    private static final int INVALID_CHOICE = -1;

    private final AuthService authService;
    private final ListService listService;
    private final Scanner input;
    private final PrintStream output;
    private boolean running = true;

    public TodoMenu(AuthService authService, ListService listService, Scanner input,
            PrintStream output) {
        this.authService = authService;
        this.listService = listService;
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
