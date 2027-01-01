package ir.aut.todo.cli;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ir.aut.todo.model.DataAccessException;
import ir.aut.todo.model.TaskList;
import ir.aut.todo.repository.InMemoryTaskListRepository;
import ir.aut.todo.repository.InMemoryTaskRepository;
import ir.aut.todo.repository.InMemoryUserRepository;
import ir.aut.todo.repository.TaskListRepository;
import ir.aut.todo.service.AuthService;
import ir.aut.todo.service.ListService;
import ir.aut.todo.service.Pbkdf2PasswordHasher;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class DataAccessFailureTest {

    private static final String ACCESS_FAILED = "دسترسی به داده ها ممکن نشد";
    private static final String NO_LISTS = "هنوز فهرستی ندارید";
    private static final String NOT_FOUND = "مورد یافت نشد";

    @ParameterizedTest
    @ValueSource(strings = {"4\nخانه", "5", "6\n1"})
    void failedSearchIsNotShownAsEmptyResult(String input) {
        String output = run(new UnavailableTaskListRepository(), input);
        assertTrue(output.contains(ACCESS_FAILED));
        assertFalse(output.contains(NO_LISTS));
        assertFalse(output.contains(NOT_FOUND));
    }

    @ParameterizedTest
    @CsvSource({"5, " + NO_LISTS, "'6\n1', " + NOT_FOUND})
    void emptyResultIsNotShownAsFailure(String input, String reply) {
        String output = run(new InMemoryTaskListRepository(), input);
        assertTrue(output.contains(reply));
        assertFalse(output.contains(ACCESS_FAILED));
    }

    @Test
    void programContinuesAfterFailure() {
        String output = run(new UnavailableTaskListRepository(), "5\n3");
        assertTrue(output.indexOf("خروج انجام شد") > output.indexOf(ACCESS_FAILED));
        assertTrue(output.contains("پایان برنامه"));
    }

    private String run(TaskListRepository listRepository, String input) {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        UserConsole console = new UserConsole(
                new Scanner(input + "\n0\n"),
                new PrintStream(output, true, StandardCharsets.UTF_8));
        AuthService authService = new AuthService(
                new InMemoryUserRepository(), new Pbkdf2PasswordHasher());
        authService.register("ali", "12345678");
        authService.login("ali", "12345678");
        ListService listService = new ListService(
                authService, listRepository, new InMemoryTaskRepository());
        List<MenuSection> sections = List.of(
                new AccountCommands(authService, console),
                new ListCommands(authService, listService, console, new TextFormatter()));
        new TodoMenu(authService, sections, console).run();
        return output.toString(StandardCharsets.UTF_8);
    }

    private static class UnavailableTaskListRepository implements TaskListRepository {

        @Override
        public long nextId() {
            throw failure();
        }

        @Override
        public void save(TaskList list) {
            throw failure();
        }

        @Override
        public Optional<TaskList> findById(long id) {
            throw failure();
        }

        @Override
        public List<TaskList> findByOwner(long ownerId) {
            throw failure();
        }

        @Override
        public void delete(long id) {
            throw failure();
        }

        private DataAccessException failure() {
            return new DataAccessException("storage is not available");
        }
    }
}
