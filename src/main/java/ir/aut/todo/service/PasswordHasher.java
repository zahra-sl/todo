package ir.aut.todo.service;

import ir.aut.todo.model.Password;
import ir.aut.todo.model.PasswordHash;

public interface PasswordHasher {

    PasswordHash hash(Password password);

    boolean matches(String rawPassword, PasswordHash passwordHash);
}
