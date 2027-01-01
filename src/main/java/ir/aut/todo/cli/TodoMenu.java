package ir.aut.todo.cli;

import ir.aut.todo.model.DataAccessException;
import ir.aut.todo.model.DomainException;
import ir.aut.todo.service.AuthService;
import java.util.List;
import java.util.NoSuchElementException;

public class TodoMenu {

    private static final int EXIT = 0;
    private static final int INVALID_CHOICE = -1;

    private final AuthService authService;
    private final List<MenuOption> options;
    private final UserConsole console;

    public TodoMenu(AuthService authService, List<MenuSection> sections, UserConsole console) {
        this.authService = authService;
        this.options = sections.stream().flatMap(section -> section.options().stream()).toList();
        this.console = console;
    }

    public void run() {
        console.show("برنامه مدیریت کارها");
        try {
            int choice = askChoice();
            while (choice != EXIT) {
                handle(choice);
                choice = askChoice();
            }
        } catch (NoSuchElementException e) {
            console.show("");
        }
        console.show("پایان برنامه");
    }

    private int askChoice() {
        showOptions();
        try {
            return Integer.parseInt(console.askTrimmed("شماره گزینه: "));
        } catch (NumberFormatException e) {
            return INVALID_CHOICE;
        }
    }

    private void showOptions() {
        console.show("");
        console.show("کاربر فعلی: " + currentUsername());
        options.forEach(option -> console.show(option.number() + ". " + option.title()));
        console.show(EXIT + ". پایان");
    }

    private String currentUsername() {
        return authService.currentUser()
                .map(user -> user.username().value())
                .orElse("مهمان");
    }

    private void handle(int choice) {
        try {
            findAction(choice).run();
        } catch (DomainException e) {
            console.show(e.getMessage());
        } catch (DataAccessException e) {
            console.show("دسترسی به داده ها ممکن نشد");
        }
    }

    private Runnable findAction(int choice) {
        return options.stream()
                .filter(option -> option.number() == choice)
                .map(MenuOption::action)
                .findFirst()
                .orElseThrow(() -> new DomainException("گزینه نامعتبر است"));
    }
}
