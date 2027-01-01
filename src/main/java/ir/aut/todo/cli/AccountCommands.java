package ir.aut.todo.cli;

import ir.aut.todo.service.AuthService;
import java.util.List;

public class AccountCommands implements MenuSection {

    private final AuthService authService;
    private final UserConsole console;

    public AccountCommands(AuthService authService, UserConsole console) {
        this.authService = authService;
        this.console = console;
    }

    @Override
    public List<MenuOption> options() {
        return List.of(
                new MenuOption(1, "ثبت نام", this::register),
                new MenuOption(2, "ورود", this::login),
                new MenuOption(3, "خروج از حساب", this::logout));
    }

    private void register() {
        String username = console.ask("نام کاربری: ");
        String password = console.ask("گذرواژه: ");
        authService.register(username, password);
        console.show("ثبت نام انجام شد");
    }

    private void login() {
        String username = console.ask("نام کاربری: ");
        String password = console.ask("گذرواژه: ");
        authService.login(username, password);
        console.show("ورود انجام شد");
    }

    private void logout() {
        authService.logout();
        console.show("خروج انجام شد");
    }
}
