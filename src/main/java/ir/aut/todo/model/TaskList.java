package ir.aut.todo.model;

public class TaskList {

    private final long id;
    private final long ownerId;
    private final ListName name;

    public TaskList(long id, long ownerId, ListName name) {
        this.id = id;
        this.ownerId = ownerId;
        this.name = name;
    }

    public long id() {
        return id;
    }

    public long ownerId() {
        return ownerId;
    }

    public ListName name() {
        return name;
    }

    public boolean isOwnedBy(long userId) {
        return ownerId == userId;
    }

    public boolean hasName(ListName name) {
        return this.name.equals(name);
    }
}
