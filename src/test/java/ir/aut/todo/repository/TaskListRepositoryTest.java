package ir.aut.todo.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ir.aut.todo.model.ListName;
import ir.aut.todo.model.TaskList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class TaskListRepositoryTest {

    private static final long ALI_ID = 1;
    private static final long SARA_ID = 2;

    private final TaskListRepository repository = new InMemoryTaskListRepository();
    private final TaskList home = list(1, ALI_ID);
    private final TaskList saraList = list(2, SARA_ID);
    private final TaskList work = list(3, ALI_ID);

    @Test
    void nextIdIsNotUsedAgainAfterDelete() {
        long first = repository.nextId();
        repository.save(list(first, ALI_ID));
        repository.delete(first);
        assertTrue(first > 0);
        assertTrue(repository.nextId() > first);
    }

    @Test
    void findByIdReturnsTheSavedList() {
        saveAll();
        assertEquals(Optional.of(home), repository.findById(1));
    }

    @Test
    void findByIdReturnsEmptyWhenNoListMatches() {
        saveAll();
        assertEquals(Optional.empty(), repository.findById(99));
    }

    @Test
    void findByOwnerReturnsOnlyListsOfTheOwnerInOrderOfId() {
        saveAll();
        assertEquals(List.of(home, work), repository.findByOwner(ALI_ID));
    }

    @Test
    void findByOwnerReturnsEmptyListWhenTheOwnerHasNoList() {
        saveAll();
        assertEquals(List.of(), repository.findByOwner(99));
    }

    @Test
    void findByOwnerReturnsListThatCannotBeChanged() {
        saveAll();
        List<TaskList> result = repository.findByOwner(ALI_ID);
        assertThrows(UnsupportedOperationException.class, () -> result.remove(0));
    }

    @Test
    void saveReplacesTheListWithTheSameId() {
        TaskList replacement = list(1, ALI_ID);
        saveAll();
        repository.save(replacement);
        assertEquals(List.of(replacement, work), repository.findByOwner(ALI_ID));
    }

    @Test
    void deleteRemovesOnlyTheGivenList() {
        saveAll();
        repository.delete(1);
        assertEquals(Optional.empty(), repository.findById(1));
        assertEquals(List.of(work), repository.findByOwner(ALI_ID));
        assertEquals(List.of(saraList), repository.findByOwner(SARA_ID));
    }

    @Test
    void deleteOfMissingIdChangesNothing() {
        saveAll();
        repository.delete(99);
        assertEquals(List.of(home, work), repository.findByOwner(ALI_ID));
        assertEquals(List.of(saraList), repository.findByOwner(SARA_ID));
    }

    private void saveAll() {
        repository.save(work);
        repository.save(saraList);
        repository.save(home);
    }

    private static TaskList list(long id, long ownerId) {
        return new TaskList(id, ownerId, new ListName("list " + id));
    }
}
