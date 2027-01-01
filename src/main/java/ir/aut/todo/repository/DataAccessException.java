package ir.aut.todo.repository;

public class DataAccessException extends RuntimeException {

    public DataAccessException(String message) {
        super(message);
    }
}
