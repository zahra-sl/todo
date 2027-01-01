package ir.aut.todo.service;

import ir.aut.todo.model.DomainException;
import ir.aut.todo.model.Password;
import ir.aut.todo.model.User;
import ir.aut.todo.model.Username;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AuthService {

    private final PasswordHasher passwordHasher = new PasswordHasher();
    private final List<User> users = new ArrayList<>();
    private Optional<User> currentUser = Optional.empty();
    private long nextUserId = 1;

    public void register(String rawUsername, String rawPassword) {
        requireGuest();
        Username username = new Username(rawUsername);
        if (findByUsername(username).isPresent()) {
            throw new DomainException("این نام کاربری قبلا ثبت شده است");
        }
        Password password = new Password(rawPassword);
        users.add(new User(nextUserId, username, passwordHasher.hash(password)));
        nextUserId++;
    }

    public void login(String rawUsername, String rawPassword) {
        requireGuest();
        User user = findByUsername(new Username(rawUsername))
                .filter(found -> passwordHasher.matches(rawPassword, found.passwordHash()))
                .orElseThrow(() -> new DomainException("نام کاربری یا گذرواژه نادرست است"));
        currentUser = Optional.of(user);
    }

    public void logout() {
        requireUser();
        currentUser = Optional.empty();
    }

    public Optional<User> currentUser() {
        return currentUser;
    }

    public User requireUser() {
        return currentUser.orElseThrow(() -> new DomainException("ابتدا وارد شوید"));
    }

    private void requireGuest() {
        if (currentUser.isPresent()) {
            throw new DomainException("ابتدا از حساب خود خارج شوید");
        }
    }

    private Optional<User> findByUsername(Username username) {
        return users.stream().filter(user -> user.hasUsername(username)).findFirst();
    }
}
