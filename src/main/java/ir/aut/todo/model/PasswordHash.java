package ir.aut.todo.model;

public record PasswordHash(String salt, String hash) {
}
