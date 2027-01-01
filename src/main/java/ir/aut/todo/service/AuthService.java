package ir.aut.todo.service;

import ir.aut.todo.model.DomainException;
import ir.aut.todo.model.Password;
import ir.aut.todo.model.PasswordHash;
import ir.aut.todo.model.User;
import ir.aut.todo.model.Username;
import ir.aut.todo.repository.UserRepository;
import java.util.Optional;

public class AuthService {

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;
    private Optional<User> currentUser = Optional.empty();

    public AuthService(UserRepository userRepository, PasswordHasher passwordHasher) {
        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
    }

    public void register(String rawUsername, String rawPassword) {
        requireGuest();
        Username username = new Username(rawUsername);
        if (userRepository.findByUsername(username).isPresent()) {
            throw new DomainException("این نام کاربری قبلا ثبت شده است");
        }
        Password password = new Password(rawPassword);
        PasswordHash passwordHash = passwordHasher.hash(password);
        userRepository.save(new User(userRepository.nextId(), username, passwordHash));
    }

    public void login(String rawUsername, String rawPassword) {
        requireGuest();
        User user = userRepository.findByUsername(new Username(rawUsername))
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
}
