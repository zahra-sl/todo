package ir.aut.todo.scenario;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ListStoriesTest {

    private static final String INVALID_NAME = "نام فهرست باید 1 تا 40 نویسه باشد";
    private static final String LIST_NOT_EMPTY =
            "این فهرست کار دارد و فقط فهرست خالی حذف می شود";

    private final Scenario scenario = new Scenario();

    @BeforeEach
    void login() {
        scenario.register("ali").login("ali");
    }

    @Test
    void story04CreatesListWithTrimmedName() {
        scenario.createList(1, "  خانه  ")
                .enter("5").shows("شناسه: 1 | نام: خانه | انجام نشده: 0")
                .verify();
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 41})
    void story04RejectsNameOutsideLimits(int length) {
        scenario.enter("4", "ک".repeat(length)).shows(INVALID_NAME)
                .enter("5").shows("هنوز فهرستی ندارید")
                .verify();
    }

    @Test
    void story04AcceptsNameWithFortyCharacters() {
        String name = "ک".repeat(40);
        scenario.createList(1, name)
                .enter("5").shows("شناسه: 1 | نام: " + name + " | انجام نشده: 0")
                .verify();
    }

    @Test
    void story04RejectsNameThatTheUserAlreadyHas() {
        scenario.createList(1, "خانه")
                .enter("4", " خانه ").shows("فهرستی با این نام دارید")
                .enter("5").shows("شناسه: 1 | نام: خانه | انجام نشده: 0")
                .verify();
    }

    @Test
    void story04AllowsTheSameNameForAnotherUser() {
        scenario.createList(1, "خانه").logout()
                .register("sara").login("sara").createList(2, "خانه")
                .enter("5").shows("شناسه: 2 | نام: خانه | انجام نشده: 0")
                .verify();
    }

    @Test
    void story05ShowsListsWithTheirUndoneCounts() {
        scenario.createList(1, "خانه").createList(2, "کار")
                .createTask(1, 1, "نان", "").createTask(2, 1, "شیر", "").markDone(1)
                .enter("5").shows(
                        "شناسه: 1 | نام: خانه | انجام نشده: 1",
                        "شناسه: 2 | نام: کار | انجام نشده: 0")
                .verify();
    }

    @Test
    void story05ShowsMessageWhenThereIsNoList() {
        scenario.enter("5").shows("هنوز فهرستی ندارید").verify();
    }

    @Test
    void story06DeletesEmptyList() {
        scenario.createList(1, "خانه")
                .enter("6", "1").shows("فهرست حذف شد")
                .enter("5").shows("هنوز فهرستی ندارید")
                .verify();
    }

    @Test
    void story06KeepsListWithUndoneTask() {
        scenario.createList(1, "خانه").createTask(1, 1, "نان", "")
                .enter("6", "1").shows(LIST_NOT_EMPTY)
                .enter("5").shows("شناسه: 1 | نام: خانه | انجام نشده: 1")
                .verify();
    }

    @Test
    void story06KeepsListWithOnlyOneDoneTask() {
        scenario.createList(1, "خانه").createTask(1, 1, "نان", "").markDone(1)
                .enter("6", "1").shows(LIST_NOT_EMPTY)
                .enter("5").shows("شناسه: 1 | نام: خانه | انجام نشده: 0")
                .verify();
    }

    @Test
    void story06DeletesListAfterItsLastTaskIsDeleted() {
        scenario.createList(1, "خانه").createTask(1, 1, "نان", "")
                .enter("11", "1", "1").shows("کار حذف شد")
                .enter("6", "1").shows("فهرست حذف شد")
                .verify();
    }
}
