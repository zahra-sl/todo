package ir.aut.todo.scenario;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class TaskStoriesTest {

    private static final String NO_TASKS = "این فهرست کاری ندارد";
    private static final String INVALID_TITLE = "عنوان کار باید 1 تا 80 نویسه باشد";
    private static final String INVALID_DATE = "تاریخ نامعتبر است";
    private static final String PAST_DEADLINE = "مهلت نباید پیش از امروز باشد";
    private static final String SAME_STATUS = "کار از قبل همین وضعیت را دارد";
    private static final String EDITED = "کار ویرایش شد";
    private static final String BREAD =
            "شناسه: 1 | عنوان: نان | اولویت: کم | مهلت: 2027-01-12 | وضعیت: انجام نشده";
    private static final String DONE_BREAD =
            "شناسه: 1 | عنوان: نان | اولویت: کم | مهلت: 2027-01-12 | وضعیت: انجام شده";

    private final Scenario scenario = new Scenario();

    @BeforeEach
    void loginAndCreateList() {
        scenario.register("ali").login("ali").createList(1, "خانه");
    }

    @Test
    void story07CreatesUndoneTaskWithTrimmedTitle() {
        scenario.enter("7", "1", "  نان  ", "3", "2027-01-10").shows("کار با شناسه 1 ایجاد شد")
                .enter("8", "1").shows("شناسه: 1 | عنوان: نان | اولویت: زیاد"
                        + " | مهلت: 2027-01-10 | وضعیت: انجام نشده")
                .verify();
    }

    @Test
    void story07AllowsDuplicateTitlesWithUniqueIds() {
        scenario.createTask(1, 1, "نان", "").createTask(2, 1, "نان", "").verify();
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 81})
    void story07RejectsTitleOutsideLimits(int length) {
        scenario.enter("7", "1", "ک".repeat(length), "1", "").shows(INVALID_TITLE)
                .enter("8", "1").shows(NO_TASKS)
                .verify();
    }

    @Test
    void story07AcceptsTitleWithEightyCharacters() {
        scenario.createTask(1, 1, "ک".repeat(80), "").verify();
    }

    @Test
    void story07RejectsUnknownPriority() {
        scenario.enter("7", "1", "نان", "4").shows("اولویت نامعتبر است")
                .enter("8", "1").shows(NO_TASKS)
                .verify();
    }

    @ParameterizedTest
    @ValueSource(strings = {"2027-02-30", "2027-13-01", "2027-1-15", "۲۰۲۷-۰۱-۱۵", "فردا"})
    void story07RejectsImpossibleDate(String deadline) {
        scenario.enter("7", "1", "نان", "1", deadline).shows(INVALID_DATE)
                .enter("8", "1").shows(NO_TASKS)
                .verify();
    }

    @Test
    void story07RejectsDeadlineBeforeToday() {
        scenario.enter("7", "1", "نان", "1", "2027-01-09").shows(PAST_DEADLINE)
                .enter("8", "1").shows(NO_TASKS)
                .verify();
    }

    @Test
    void story08ShowsOnlyTasksOfTheChosenList() {
        scenario.createList(2, "کار")
                .createTask(1, 1, "نان", "2027-01-12")
                .createTask(2, 2, "گزارش", "")
                .createTask(3, 1, "شیر", "")
                .markDone(3)
                .enter("8", "1").shows(BREAD, "شناسه: 3 | عنوان: شیر | اولویت: کم"
                        + " | مهلت: بدون مهلت | وضعیت: انجام شده")
                .verify();
    }

    @Test
    void story08ShowsMessageForEmptyList() {
        scenario.enter("8", "1").shows(NO_TASKS).verify();
    }

    @Test
    void story09ChangesAllValuesTogether() {
        scenario.createTask(1, 1, "نان", "2027-01-12")
                .enter("9", "1", " شیر ", "3", "2027-02-01").shows(EDITED)
                .enter("8", "1").shows("شناسه: 1 | عنوان: شیر | اولویت: زیاد"
                        + " | مهلت: 2027-02-01 | وضعیت: انجام نشده")
                .verify();
    }

    @Test
    void story09KeepsValuesThatAreNotEntered() {
        scenario.createTask(1, 1, "نان", "2027-01-12")
                .enter("9", "1", "", "", "").shows(EDITED)
                .enter("8", "1").shows(BREAD)
                .verify();
    }

    @Test
    void story09RemovesDeadline() {
        scenario.createTask(1, 1, "نان", "2027-01-12")
                .enter("9", "1", "", "", "-").shows(EDITED)
                .enter("8", "1").shows("شناسه: 1 | عنوان: نان | اولویت: کم"
                        + " | مهلت: بدون مهلت | وضعیت: انجام نشده")
                .verify();
    }

    @ParameterizedTest
    @CsvSource({
        "'   ', 3, 2027-02-01, " + INVALID_TITLE,
        "شیر, 7, 2027-02-01, اولویت نامعتبر است",
        "شیر, 3, 2027-02-30, " + INVALID_DATE,
        "شیر, 3, 2027-01-09, " + PAST_DEADLINE
    })
    void story09SavesNothingWhenOneValueIsInvalid(
            String title, String priority, String deadline, String reply) {
        scenario.createTask(1, 1, "نان", "2027-01-12")
                .enter("9", "1", title, priority, deadline).shows(reply)
                .enter("8", "1").shows(BREAD)
                .verify();
    }

    @Test
    void story09RejectsDoneTaskBeforeAskingForValues() {
        scenario.createTask(1, 1, "نان", "2027-01-12").markDone(1)
                .enter("9", "1").shows("فقط کار انجام نشده قابل ویرایش است")
                .enter("8", "1").shows(DONE_BREAD)
                .verify();
    }

    @Test
    void story09ChangesOnlyTheTitleOfAnOverdueTask() {
        scenario.createTask(1, 1, "شیر", "2027-01-12")
                .on(Scenario.TODAY.plusDays(10))
                .enter("9", "1", "نان", "", "").shows(EDITED)
                .enter("8", "1").shows(BREAD)
                .verify();
    }

    @Test
    void story09RejectsTheSamePastDeadlineAsNewValue() {
        scenario.createTask(1, 1, "نان", "2027-01-12")
                .on(Scenario.TODAY.plusDays(10))
                .enter("9", "1", "شیر", "", "2027-01-12").shows(PAST_DEADLINE)
                .enter("8", "1").shows(BREAD)
                .verify();
    }

    @Test
    void story10ChangesStatusInBothDirectionsWithTheCount() {
        scenario.createTask(1, 1, "نان", "2027-01-12")
                .markDone(1)
                .enter("8", "1").shows(DONE_BREAD)
                .enter("5").shows("شناسه: 1 | نام: خانه | انجام نشده: 0")
                .markUndone(1)
                .enter("8", "1").shows(BREAD)
                .enter("5").shows("شناسه: 1 | نام: خانه | انجام نشده: 1")
                .verify();
    }

    @Test
    void story10RejectsTheSameStatus() {
        scenario.createTask(1, 1, "نان", "2027-01-12")
                .enter("10", "1", "1").shows(SAME_STATUS)
                .markDone(1)
                .enter("10", "1", "2").shows(SAME_STATUS)
                .enter("8", "1").shows(DONE_BREAD)
                .verify();
    }

    @Test
    void story10RejectsUnknownStatus() {
        scenario.createTask(1, 1, "نان", "2027-01-12")
                .enter("10", "1", "3").shows("وضعیت نامعتبر است")
                .enter("8", "1").shows(BREAD)
                .verify();
    }

    @Test
    void story11DeletesUndoneTaskAfterConfirmation() {
        scenario.createTask(1, 1, "نان", "2027-01-12")
                .enter("11", "1").shows(BREAD, "این کار حذف شود؟ (1 بله، 2 خیر):")
                .enter("1").shows("کار حذف شد")
                .enter("8", "1").shows(NO_TASKS)
                .enter("11", "1").shows(Scenario.NOT_FOUND)
                .verify();
    }

    @Test
    void story11DeletesDoneTask() {
        scenario.createTask(1, 1, "نان", "2027-01-12").markDone(1)
                .enter("11", "1", "1").shows("کار حذف شد")
                .enter("8", "1").shows(NO_TASKS)
                .verify();
    }

    @ParameterizedTest
    @ValueSource(strings = {"2", "", "x"})
    void story11KeepsTaskWithoutConfirmation(String answer) {
        scenario.createTask(1, 1, "نان", "2027-01-12")
                .enter("11", "1", answer).shows("حذف لغو شد و کار باقی ماند")
                .enter("8", "1").shows(BREAD)
                .verify();
    }
}
