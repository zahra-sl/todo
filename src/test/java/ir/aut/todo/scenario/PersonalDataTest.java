package ir.aut.todo.scenario;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class PersonalDataTest {

    private static final String ALI_LIST_ID = "1";
    private static final String ALI_TASK_ID = "1";
    private static final String MISSING_ID = "99";

    private final Scenario scenario = new Scenario();

    @BeforeEach
    void createDataOfAliAndLoginAsSara() {
        scenario.register("ali").login("ali")
                .createList(1, "خانه").createTask(1, 1, "نان", "2027-01-12").logout()
                .register("sara").login("sara");
    }

    @ParameterizedTest
    @ValueSource(strings = {ALI_LIST_ID, MISSING_ID})
    void missingAndForeignListsGiveTheSameReply(String listId) {
        scenario.enter("6", listId).shows(Scenario.NOT_FOUND)
                .enter("7", listId, "شیر", "1", "").shows(Scenario.NOT_FOUND)
                .enter("8", listId).shows(Scenario.NOT_FOUND)
                .verify();
    }

    @ParameterizedTest
    @ValueSource(strings = {ALI_TASK_ID, MISSING_ID})
    void missingAndForeignTasksGiveTheSameReply(String taskId) {
        scenario.enter("9", taskId).shows(Scenario.NOT_FOUND)
                .enter("10", taskId, "2").shows(Scenario.NOT_FOUND)
                .enter("11", taskId).shows(Scenario.NOT_FOUND)
                .verify();
    }

    @Test
    void userSeesNoDataOfAnotherUser() {
        scenario.on(Scenario.TODAY.plusDays(10))
                .enter("5").shows("هنوز فهرستی ندارید")
                .enter("12").shows("کار عقب افتاده ای ندارید")
                .verify();
    }

    @Test
    void rejectedRequestsDoNotChangeForeignData() {
        scenario.enter("6", ALI_LIST_ID).shows(Scenario.NOT_FOUND)
                .enter("7", ALI_LIST_ID, "شیر", "1", "").shows(Scenario.NOT_FOUND)
                .enter("10", ALI_TASK_ID, "2").shows(Scenario.NOT_FOUND)
                .logout().login("ali")
                .enter("5").shows("شناسه: 1 | نام: خانه | انجام نشده: 1")
                .enter("8", ALI_LIST_ID).shows("شناسه: 1 | عنوان: نان | اولویت: کم"
                        + " | مهلت: 2027-01-12 | وضعیت: انجام نشده")
                .verify();
    }

    @ParameterizedTest
    @ValueSource(strings = {"6", "8", "9", "11"})
    void idMustBeNumber(String option) {
        scenario.enter(option, "abc").shows("شناسه باید عدد باشد").verify();
    }
}
