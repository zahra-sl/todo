package ir.aut.todo.model;

public record TaskTitle(String value) {

    private static final int MAX_LENGTH = 80;

    public TaskTitle {
        value = value.strip();
        if (value.isEmpty() || value.length() > MAX_LENGTH) {
            throw new DomainException("عنوان کار باید 1 تا " + MAX_LENGTH + " نویسه باشد");
        }
    }
}
