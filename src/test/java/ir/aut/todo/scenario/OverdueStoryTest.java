package ir.aut.todo.scenario;

import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class OverdueStoryTest {

    private static final LocalDate LATER = Scenario.TODAY.plusDays(10);
    private static final String NO_OVERDUE = "کار عقب افتاده ای ندارید";

    private final Scenario scenario = new Scenario();

    @BeforeEach
    void loginAndCreateLists() {
        scenario.register("ali").login("ali").createList(1, "خانه").createList(2, "کار");
    }

    @Test
    void story12SortsTasksOfAllListsByDeadlineThenId() {
        scenario.createTask(1, 2, "گزارش", "2027-01-15")
                .createTask(2, 1, "نان", "2027-01-15")
                .createTask(3, 1, "شیر", "2027-01-12")
                .on(LATER)
                .enter("12").shows(
                        overdue("خانه", 3, "شیر", "2027-01-12"),
                        overdue("کار", 1, "گزارش", "2027-01-15"),
                        overdue("خانه", 2, "نان", "2027-01-15"))
                .verify();
    }

    @Test
    void story12LeavesOutDoneTasksAndTasksWithoutDeadline() {
        scenario.createTask(1, 1, "نان", "2027-01-12").markDone(1)
                .createTask(2, 1, "شیر", "")
                .on(LATER)
                .enter("12").shows(NO_OVERDUE)
                .markUndone(1)
                .enter("12").shows(overdue("خانه", 1, "نان", "2027-01-12"))
                .verify();
    }

    @Test
    void story12StartsOneDayAfterTheDeadline() {
        scenario.createTask(1, 1, "نان", "2027-01-20")
                .on(LATER)
                .enter("12").shows(NO_OVERDUE)
                .on(LATER.plusDays(1))
                .enter("12").shows(overdue("خانه", 1, "نان", "2027-01-20"))
                .verify();
    }

    @Test
    void story12ShowsMessageWhenThereIsNoOverdueTask() {
        scenario.enter("12").shows(NO_OVERDUE).verify();
    }

    private String overdue(String listName, int id, String title, String deadline) {
        return "فهرست: " + listName + " | شناسه: " + id + " | عنوان: " + title
                + " | اولویت: کم | مهلت: " + deadline + " | وضعیت: انجام نشده";
    }
}
