package ir.aut.todo.cli;

import ir.aut.todo.model.DomainException;
import java.io.PrintStream;
import java.util.Scanner;

public class UserConsole {

    private final Scanner input;
    private final PrintStream output;

    public UserConsole(Scanner input, PrintStream output) {
        this.input = input;
        this.output = output;
    }

    public void show(String text) {
        output.println(text);
    }

    public String ask(String prompt) {
        output.print(prompt);
        output.flush();
        return input.nextLine();
    }

    public String askTrimmed(String prompt) {
        return ask(prompt).strip();
    }

    public long askId(String prompt) {
        try {
            return Long.parseLong(askTrimmed(prompt));
        } catch (NumberFormatException e) {
            throw new DomainException("شناسه باید عدد باشد");
        }
    }
}
