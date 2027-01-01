package ir.aut.todo.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class TaskTest {

    private static final LocalDate TODAY = LocalDate.of(2027, 1, 10);
    private static final LocalDate TOMORROW = TODAY.plusDays(1);
    private static final TaskTitle TITLE = new TaskTitle("نان");
    private static final TaskTitle NEW_TITLE = new TaskTitle("شیر");
    private static final Optional<Deadline> DEADLINE = Optional.of(Deadline.of(TODAY, TODAY));

    private final Task task = new Task(1, 2, TITLE, Priority.LOW, DEADLINE);

    @Test
    void startsUndone() {
        assertEquals(TaskStatus.UNDONE, task.status());
        assertFalse(task.isDone());
    }

    @Test
    void belongsOnlyToItsList() {
        assertTrue(task.belongsTo(2));
        assertFalse(task.belongsTo(1));
    }

    @Test
    void editReplacesAllValues() {
        task.edit(NEW_TITLE, Priority.HIGH, Optional.empty());
        assertEquals(NEW_TITLE, task.title());
        assertEquals(Priority.HIGH, task.priority());
        assertEquals(Optional.empty(), task.deadline());
    }

    @Test
    void doneTaskRejectsEditAndKeepsItsValues() {
        task.changeStatus(TaskStatus.DONE);
        assertThrows(TaskDoneException.class,
                () -> task.edit(NEW_TITLE, Priority.HIGH, Optional.empty()));
        assertEquals(TITLE, task.title());
        assertEquals(Priority.LOW, task.priority());
        assertEquals(DEADLINE, task.deadline());
    }

    @Test
    void statusChangesInBothDirections() {
        task.changeStatus(TaskStatus.DONE);
        assertTrue(task.isDone());
        task.changeStatus(TaskStatus.UNDONE);
        assertFalse(task.isDone());
    }

    @Test
    void rejectsTheStatusItAlreadyHas() {
        assertThrows(DomainException.class, () -> task.changeStatus(TaskStatus.UNDONE));
        task.changeStatus(TaskStatus.DONE);
        assertThrows(DomainException.class, () -> task.changeStatus(TaskStatus.DONE));
    }

    @Test
    void isOverdueOnlyAfterItsDeadline() {
        assertFalse(task.isOverdue(TODAY));
        assertTrue(task.isOverdue(TOMORROW));
    }

    @Test
    void doneTaskIsNotOverdue() {
        task.changeStatus(TaskStatus.DONE);
        assertFalse(task.isOverdue(TOMORROW));
    }

    @Test
    void taskWithoutDeadlineIsNotOverdue() {
        task.edit(TITLE, Priority.LOW, Optional.empty());
        assertFalse(task.isOverdue(TOMORROW));
    }

    @Test
    void overdueTaskKeepsItsDeadlineWhenOnlyTheTitleChanges() {
        task.edit(NEW_TITLE, task.priority(), task.deadline());
        assertEquals(NEW_TITLE, task.title());
        assertTrue(task.isOverdue(TOMORROW));
    }
}
