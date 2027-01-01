package ir.aut.todo.model;

public class User {

    private final long id;
    private final Username username;
    private final PasswordHash passwordHash;

    public User(long id, Username username, PasswordHash passwordHash) {
        this.id = id;
        this.username = username;
        this.passwordHash = passwordHash;
    }

    public long id() {
        return id;
    }

    public Username username() {
        return username;
    }

    public PasswordHash passwordHash() {
        return passwordHash;
    }

    public boolean hasUsername(Username username) {
        return this.username.equals(username);
    }
}
