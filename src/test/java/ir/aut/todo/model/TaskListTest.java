package ir.aut.todo.model;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class TaskListTest {

    private final TaskList list = new TaskList(1, 5, new ListName("خرید"));

    @Test
    void recognizesItsOwner() {
        assertTrue(list.isOwnedBy(5));
        assertFalse(list.isOwnedBy(1));
    }

    @Test
    void recognizesItsName() {
        assertTrue(list.hasName(new ListName(" خرید ")));
        assertFalse(list.hasName(new ListName("کار")));
    }
}
