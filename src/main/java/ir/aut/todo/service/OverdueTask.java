package ir.aut.todo.service;

import ir.aut.todo.model.ListName;
import ir.aut.todo.model.Task;

public record OverdueTask(Task task, ListName listName) {
}
