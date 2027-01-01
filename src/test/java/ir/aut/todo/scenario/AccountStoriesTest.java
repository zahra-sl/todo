package ir.aut.todo.scenario;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class AccountStoriesTest {

    private static final String WRONG_LOGIN = "نام کاربری یا گذرواژه نادرست است";

    private final Scenario scenario = new Scenario();

    @Test
    void story01RegistersWithTrimmedUsername() {
        scenario.register("  زهرا  ").login("زهرا").verify();
    }

    @Test
    void story01RejectsUsernameTakenAfterTrimming() {
        scenario.register("ali")
                .enter("1", " ali ", "87654321").shows("این نام کاربری قبلا ثبت شده است")
                .enter("2", "ali", "87654321").shows(WRONG_LOGIN)
                .login("ali")
                .verify();
    }

    @Test
    void story01RequiresUsername() {
        scenario.enter("1", "   ", "12345678").shows("نام کاربری الزامی است").verify();
    }

    @Test
    void story01RejectsInvalidPasswordAndCreatesNoUser() {
        scenario.enter("1", "ali", "").shows("گذرواژه الزامی است")
                .enter("1", "ali", "1234567").shows("گذرواژه باید دست کم 8 نویسه باشد")
                .enter("2", "ali", "1234567").shows(WRONG_LOGIN)
                .register("ali")
                .verify();
    }

    @Test
    void story02LogsInWithTheCorrectPair() {
        scenario.register("ali").login("ali")
                .enter("5").shows("هنوز فهرستی ندارید")
                .verify();
    }

    @ParameterizedTest
    @ValueSource(strings = {"87654321", "1234567", " 12345678", ""})
    void story02RejectsWrongPasswordAndStaysGuest(String password) {
        scenario.register("ali")
                .enter("2", "ali", password).shows(WRONG_LOGIN)
                .enter("5").shows(Scenario.LOGIN_REQUIRED)
                .verify();
    }

    @Test
    void story02RejectsUnknownUsernameWithTheSameMessage() {
        scenario.register("ali")
                .enter("2", "sara", "12345678").shows(WRONG_LOGIN)
                .enter("5").shows(Scenario.LOGIN_REQUIRED)
                .verify();
    }

    @Test
    void story02KeepsTheCurrentUserUntilLogout() {
        scenario.register("ali").register("sara").login("ali")
                .enter("2", "sara", "12345678").shows("ابتدا از حساب خود خارج شوید")
                .verify();
    }

    @ParameterizedTest
    @ValueSource(strings = {"3", "4", "5", "6", "7", "8", "9", "10", "11", "12"})
    void story03RequiresLoginAgainAfterLogout(String option) {
        scenario.enter(option).shows(Scenario.LOGIN_REQUIRED)
                .register("ali").login("ali").logout()
                .enter(option).shows(Scenario.LOGIN_REQUIRED)
                .verify();
    }

    @Test
    void story03KeepsDataForTheNextLogin() {
        scenario.register("ali").login("ali").createList(1, "خانه")
                .logout().login("ali")
                .enter("5").shows("شناسه: 1 | نام: خانه | انجام نشده: 0")
                .verify();
    }
}
