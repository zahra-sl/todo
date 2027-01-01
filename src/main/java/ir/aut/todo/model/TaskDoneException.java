package ir.aut.todo.model;

public class TaskDoneException extends DomainException {

    public TaskDoneException() {
        super("فقط کار انجام نشده قابل ویرایش است");
    }
}
