package ir.aut.todo;

import ir.aut.todo.cli.TodoMenu;
import ir.aut.todo.service.AuthService;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public final class TodoApplication {

    private TodoApplication() {
    }

    public static void main(String[] args) {
        run(System.in, new PrintStream(System.out, true, StandardCharsets.UTF_8));
    }

    public static void run(InputStream input, PrintStream output) {
        AuthService authService = new AuthService();
        Scanner scanner = new Scanner(input, StandardCharsets.UTF_8);
        new TodoMenu(authService, scanner, output).run();
    }
}
