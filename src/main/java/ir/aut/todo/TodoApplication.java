package ir.aut.todo;

import ir.aut.todo.cli.AccountCommands;
import ir.aut.todo.cli.ListCommands;
import ir.aut.todo.cli.MenuSection;
import ir.aut.todo.cli.TaskCommands;
import ir.aut.todo.cli.TaskForm;
import ir.aut.todo.cli.TextFormatter;
import ir.aut.todo.cli.TodoMenu;
import ir.aut.todo.cli.UserConsole;
import ir.aut.todo.repository.InMemoryTaskListRepository;
import ir.aut.todo.repository.InMemoryTaskRepository;
import ir.aut.todo.repository.InMemoryUserRepository;
import ir.aut.todo.repository.TaskRepository;
import ir.aut.todo.service.AuthService;
import ir.aut.todo.service.ListService;
import ir.aut.todo.service.Pbkdf2PasswordHasher;
import ir.aut.todo.service.TaskService;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.util.List;
import java.util.Scanner;

public final class TodoApplication {

    private TodoApplication() {
    }

    public static void main(String[] args) {
        PrintStream output = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        run(System.in, output, Clock.systemDefaultZone());
    }

    public static void run(InputStream input, PrintStream output, Clock clock) {
        TaskRepository taskRepository = new InMemoryTaskRepository();
        AuthService authService = new AuthService(
                new InMemoryUserRepository(), new Pbkdf2PasswordHasher());
        ListService listService = new ListService(
                authService, new InMemoryTaskListRepository(), taskRepository);
        TaskService taskService = new TaskService(listService, taskRepository, clock);
        UserConsole console = new UserConsole(
                new Scanner(input, StandardCharsets.UTF_8), output);
        TextFormatter formatter = new TextFormatter();
        List<MenuSection> sections = List.of(
                new AccountCommands(authService, console),
                new ListCommands(authService, listService, console, formatter),
                new TaskCommands(
                        authService, taskService, console, new TaskForm(console), formatter));
        new TodoMenu(authService, sections, console).run();
    }
}
