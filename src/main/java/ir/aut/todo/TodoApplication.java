package ir.aut.todo;

import ir.aut.todo.cli.TodoMenu;
import ir.aut.todo.model.Task;
import ir.aut.todo.repository.InMemoryUserRepository;
import ir.aut.todo.service.AuthService;
import ir.aut.todo.service.ListService;
import ir.aut.todo.service.TaskService;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.util.ArrayList;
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
        List<Task> tasks = new ArrayList<>();
        AuthService authService = new AuthService(new InMemoryUserRepository());
        ListService listService = new ListService(authService, tasks);
        TaskService taskService = new TaskService(listService, tasks, clock);
        Scanner scanner = new Scanner(input, StandardCharsets.UTF_8);
        new TodoMenu(authService, listService, taskService, scanner, output).run();
    }
}
