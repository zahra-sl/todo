package ir.aut.todo.service;

import ir.aut.todo.model.Password;
import ir.aut.todo.model.PasswordHash;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class Pbkdf2PasswordHasher implements PasswordHasher {

    private static final String ALGORITHM = "PBKDF2WithHmacSHA512";
    private static final int ITERATIONS = 210_000;
    private static final int KEY_LENGTH_IN_BITS = 256;
    private static final int SALT_LENGTH_IN_BYTES = 16;

    private final SecureRandom random = new SecureRandom();

    @Override
    public PasswordHash hash(Password password) {
        byte[] salt = new byte[SALT_LENGTH_IN_BYTES];
        random.nextBytes(salt);
        byte[] hash = derive(password.value(), salt);
        return new PasswordHash(encode(salt), encode(hash));
    }

    @Override
    public boolean matches(String rawPassword, PasswordHash passwordHash) {
        byte[] hash = derive(rawPassword, decode(passwordHash.salt()));
        return MessageDigest.isEqual(hash, decode(passwordHash.hash()));
    }

    private byte[] derive(String rawPassword, byte[] salt) {
        try {
            PBEKeySpec spec = new PBEKeySpec(
                    rawPassword.toCharArray(), salt, ITERATIONS, KEY_LENGTH_IN_BITS);
            return SecretKeyFactory.getInstance(ALGORITHM).generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Password hashing is not available", e);
        }
    }

    private String encode(byte[] bytes) {
        return Base64.getEncoder().encodeToString(bytes);
    }

    private byte[] decode(String text) {
        return Base64.getDecoder().decode(text);
    }
}
