package ir.aut.todo.model;

public record Password(String value) {

    private static final int MIN_LENGTH = 8;

    public Password {
        if (value.isBlank()) {
            throw new DomainException("گذرواژه الزامی است");
        }
        if (value.length() < MIN_LENGTH) {
            throw new DomainException("گذرواژه باید دست کم " + MIN_LENGTH + " نویسه باشد");
        }
    }
}
