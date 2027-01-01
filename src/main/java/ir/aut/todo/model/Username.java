package ir.aut.todo.model;

public record Username(String value) {

    public Username {
        value = value.strip();
        if (value.isEmpty()) {
            throw new DomainException("نام کاربری الزامی است");
        }
    }
}
