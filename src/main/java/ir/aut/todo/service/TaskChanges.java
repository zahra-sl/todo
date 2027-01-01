package ir.aut.todo.service;

import ir.aut.todo.model.Priority;
import java.time.LocalDate;
import java.util.Optional;

public record TaskChanges(Optional<String> title, Optional<Priority> priority,
        Optional<LocalDate> deadline, boolean removesDeadline) {
}
