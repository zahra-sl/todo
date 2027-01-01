package ir.aut.todo.model;

import java.time.LocalDate;

public final class Deadline {

    private final LocalDate date;

    private Deadline(LocalDate date) {
        this.date = date;
    }

    public static Deadline of(LocalDate date, LocalDate today) {
        if (date.isBefore(today)) {
            throw new DomainException("مهلت نباید پیش از امروز باشد");
        }
        return new Deadline(date);
    }

    public LocalDate date() {
        return date;
    }

    public boolean isBefore(LocalDate today) {
        return date.isBefore(today);
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Deadline deadline && date.equals(deadline.date);
    }

    @Override
    public int hashCode() {
        return date.hashCode();
    }
}
