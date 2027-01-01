package ir.aut.todo.cli;

import ir.aut.todo.model.TaskList;
import ir.aut.todo.service.AuthService;
import ir.aut.todo.service.ListService;
import ir.aut.todo.service.ListSummary;
import java.util.List;

public class ListCommands implements MenuSection {

    private final AuthService authService;
    private final ListService listService;
    private final UserConsole console;
    private final TextFormatter formatter;

    public ListCommands(AuthService authService, ListService listService, UserConsole console,
            TextFormatter formatter) {
        this.authService = authService;
        this.listService = listService;
        this.console = console;
        this.formatter = formatter;
    }

    @Override
    public List<MenuOption> options() {
        return List.of(
                new MenuOption(4, "ایجاد فهرست", this::createList),
                new MenuOption(5, "مشاهده فهرست ها", this::viewLists),
                new MenuOption(6, "حذف فهرست", this::deleteList));
    }

    private void createList() {
        authService.requireUser();
        TaskList list = listService.createList(console.ask("نام فهرست: "));
        console.show("فهرست با شناسه " + list.id() + " ایجاد شد");
    }

    private void viewLists() {
        List<ListSummary> summaries = listService.viewLists();
        if (summaries.isEmpty()) {
            console.show("هنوز فهرستی ندارید");
        }
        summaries.forEach(summary -> console.show(formatter.format(summary)));
    }

    private void deleteList() {
        authService.requireUser();
        listService.deleteList(console.askId("شناسه فهرست: "));
        console.show("فهرست حذف شد");
    }
}
