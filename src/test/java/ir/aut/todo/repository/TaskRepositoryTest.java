package ir.aut.todo.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ir.aut.todo.model.Priority;
import ir.aut.todo.model.Task;
import ir.aut.todo.model.TaskTitle;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class TaskRepositoryTest {

    private static final long HOME_ID = 1;
    private static final long WORK_ID = 2;

    private final TaskRepository repository = new InMemoryTaskRepository();
    private final Task bread = task(1, HOME_ID);
    private final Task report = task(2, WORK_ID);
    private final Task milk = task(3, HOME_ID);

    @Test
    void nextIdIsNotUsedAgainAfterDelete() {
        long first = repository.nextId();
        repository.save(task(first, HOME_ID));
        repository.delete(first);
        assertTrue(first > 0);
        assertTrue(repository.nextId() > first);
    }

    @Test
    void findByIdReturnsTheSavedTask() {
        saveAll();
        assertEquals(Optional.of(bread), repository.findById(1));
    }

    @Test
    void findByIdReturnsEmptyWhenNoTaskMatches() {
        saveAll();
        assertEquals(Optional.empty(), repository.findById(99));
    }

    @Test
    void findByListReturnsOnlyTasksOfTheListInOrderOfId() {
        saveAll();
        assertEquals(List.of(bread, milk), repository.findByList(HOME_ID));
    }

    @Test
    void findByListReturnsEmptyListWhenTheListHasNoTask() {
        saveAll();
        assertEquals(List.of(), repository.findByList(99));
    }

    @Test
    void findByListReturnsListThatCannotBeChanged() {
        saveAll();
        List<Task> result = repository.findByList(HOME_ID);
        assertThrows(UnsupportedOperationException.class, () -> result.remove(0));
    }

    @Test
    void saveReplacesTheTaskWithTheSameId() {
        Task replacement = task(1, HOME_ID);
        saveAll();
        repository.save(replacement);
        assertEquals(List.of(replacement, milk), repository.findByList(HOME_ID));
    }

    @Test
    void deleteRemovesOnlyTheGivenTask() {
        saveAll();
        repository.delete(1);
        assertEquals(Optional.empty(), repository.findById(1));
        assertEquals(List.of(milk), repository.findByList(HOME_ID));
        assertEquals(List.of(report), repository.findByList(WORK_ID));
    }

    @Test
    void deleteOfMissingIdChangesNothing() {
        saveAll();
        repository.delete(99);
        assertEquals(List.of(bread, milk), repository.findByList(HOME_ID));
        assertEquals(List.of(report), repository.findByList(WORK_ID));
    }

    private void saveAll() {
        repository.save(milk);
        repository.save(report);
        repository.save(bread);
    }

    private static Task task(long id, long listId) {
        return new Task(id, listId, new TaskTitle("task " + id), Priority.LOW, Optional.empty());
    }
}
