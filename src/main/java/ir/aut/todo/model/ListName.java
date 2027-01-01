package ir.aut.todo.model;

public record ListName(String value) {

    private static final int MAX_LENGTH = 40;

    public ListName {
        value = value.strip();
        if (value.isEmpty() || value.length() > MAX_LENGTH) {
            throw new DomainException("نام فهرست باید 1 تا " + MAX_LENGTH + " نویسه باشد");
        }
    }
}
