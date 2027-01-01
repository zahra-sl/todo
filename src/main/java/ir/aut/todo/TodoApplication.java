package ir.aut.todo;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

public final class TodoApplication {

    private TodoApplication() {
    }

    public static void main(String[] args) {
        PrintStream output = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        output.println("برنامه مدیریت کارها");
    }
}
