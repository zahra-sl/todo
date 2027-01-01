package ir.aut.todo.service;

import ir.aut.todo.model.DomainException;

public class NotFoundException extends DomainException {

    public NotFoundException() {
        super("مورد یافت نشد");
    }
}
