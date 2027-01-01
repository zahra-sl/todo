package ir.aut.todo.cli;

import ir.aut.todo.model.DomainException;
import ir.aut.todo.model.Priority;
import ir.aut.todo.model.TaskStatus;
import ir.aut.todo.service.TaskChanges;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Optional;

public class TaskForm {

    private static final String REMOVE_DEADLINE = "-";

    private final UserConsole console;

    public TaskForm(UserConsole console) {
        this.console = console;
    }

    public Priority askPriority() {
        return parsePriority(console.askTrimmed("اولویت (1 کم، 2 متوسط، 3 زیاد): "));
    }

    public Optional<LocalDate> askDeadline() {
        return parseDeadline(
                console.askTrimmed("مهلت به شکل yyyy-MM-dd (خالی برای بدون مهلت): "));
    }

    public TaskStatus askStatus() {
        return switch (console.askTrimmed("وضعیت تازه (1 انجام نشده، 2 انجام شده): ")) {
            case "1" -> TaskStatus.UNDONE;
            case "2" -> TaskStatus.DONE;
            default -> throw new DomainException("وضعیت نامعتبر است");
        };
    }

    public TaskChanges askChanges() {
        String title = console.ask("عنوان تازه: ");
        String priority = console.askTrimmed("اولویت تازه (1 کم، 2 متوسط، 3 زیاد): ");
        String deadline = console.askTrimmed(
                "مهلت تازه به شکل yyyy-MM-dd (- برای حذف مهلت): ");
        boolean removesDeadline = deadline.equals(REMOVE_DEADLINE);
        return new TaskChanges(
                title.isEmpty() ? Optional.empty() : Optional.of(title),
                priority.isEmpty() ? Optional.empty() : Optional.of(parsePriority(priority)),
                removesDeadline ? Optional.empty() : parseDeadline(deadline),
                removesDeadline);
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
}
