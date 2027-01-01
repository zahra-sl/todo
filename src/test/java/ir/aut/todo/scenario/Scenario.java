package ir.aut.todo.scenario;

import static org.junit.jupiter.api.Assertions.assertEquals;

import ir.aut.todo.TodoApplication;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

class Scenario {

    static final LocalDate TODAY = LocalDate.of(2027, 1, 10);
    static final String PASSWORD = "12345678";
    static final String NOT_FOUND = "مورد یافت نشد";
    static final String LOGIN_REQUIRED = "ابتدا وارد شوید";

    private record Step(LocalDate date, List<String> input, String reply) {
    }

    private final List<Step> steps = new ArrayList<>();
    private final ScenarioClock clock = new ScenarioClock();
    private final ByteArrayOutputStream output = new ByteArrayOutputStream();
    private LocalDate date = TODAY;
    private List<String> input = List.of();

    Scenario on(LocalDate newDate) {
        date = newDate;
        return this;
    }

    Scenario enter(String... lines) {
        input = List.of(lines);
        return this;
    }

    Scenario shows(String... lines) {
        steps.add(new Step(date, input, String.join("\n", lines)));
        return this;
    }

    Scenario register(String username) {
        return enter("1", username, PASSWORD).shows("ثبت نام انجام شد");
    }

    Scenario login(String username) {
        return enter("2", username, PASSWORD).shows("ورود انجام شد");
    }

    Scenario logout() {
        return enter("3").shows("خروج انجام شد");
    }

    Scenario createList(int expectedId, String name) {
        return enter("4", name).shows("فهرست با شناسه " + expectedId + " ایجاد شد");
    }

    Scenario createTask(int expectedId, int listId, String title, String deadline) {
        return enter("7", String.valueOf(listId), title, "1", deadline)
                .shows("کار با شناسه " + expectedId + " ایجاد شد");
    }

    Scenario markDone(int taskId) {
        return enter("10", String.valueOf(taskId), "2").shows("وضعیت کار تغییر کرد");
    }

    Scenario markUndone(int taskId) {
        return enter("10", String.valueOf(taskId), "1").shows("وضعیت کار تغییر کرد");
    }

    void verify() {
        enter("0").shows("پایان برنامه");
        List<String> replies = run();
        int lastLine = 0;
        for (Step step : steps) {
            lastLine += step.input().size();
            assertEquals(step.reply(), replies.get(lastLine), () -> "after " + step.input());
        }
    }

    private List<String> run() {
        List<String> replies = new ArrayList<>();
        List<String> lines = steps.stream().flatMap(step -> step.input().stream()).toList();
        List<LocalDate> dates = steps.stream()
                .flatMap(step -> step.input().stream().map(line -> step.date()))
                .toList();
        ScriptedInput scriptedInput = new ScriptedInput(() -> {
            int next = replies.size();
            replies.add(takeReply());
            if (next == lines.size()) {
                return Optional.empty();
            }
            clock.moveTo(dates.get(next));
            return Optional.of(lines.get(next));
        });
        PrintStream printStream = new PrintStream(output, true, StandardCharsets.UTF_8);
        TodoApplication.run(scriptedInput, printStream, clock);
        replies.add(takeReply());
        return replies;
    }

    private String takeReply() {
        String text = output.toString(StandardCharsets.UTF_8).replace("\r\n", "\n");
        output.reset();
        return text.split("\n\n", 2)[0].strip();
    }
}
