package ir.aut.todo.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class DeadlineTest {

    private static final LocalDate TODAY = LocalDate.of(2027, 1, 10);

    @Test
    void rejectsYesterday() {
        LocalDate yesterday = TODAY.minusDays(1);
        assertThrows(DomainException.class, () -> Deadline.of(yesterday, TODAY));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1, 365})
    void acceptsTodayAndLater(int daysAfterToday) {
        LocalDate date = TODAY.plusDays(daysAfterToday);
        assertEquals(date, Deadline.of(date, TODAY).date());
    }

    @Test
    void isBeforeOnlyLaterDays() {
        Deadline deadline = Deadline.of(TODAY, TODAY);
        assertFalse(deadline.isBefore(TODAY));
        assertTrue(deadline.isBefore(TODAY.plusDays(1)));
    }

    @Test
    void isEqualForTheSameDate() {
        assertEquals(Deadline.of(TODAY, TODAY), Deadline.of(TODAY, TODAY.minusDays(1)));
    }
}
