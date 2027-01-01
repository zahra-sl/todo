package ir.aut.todo.service;

import ir.aut.todo.model.TaskList;

public record ListSummary(TaskList list, long undoneCount) {
}
