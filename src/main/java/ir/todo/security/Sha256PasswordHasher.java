package ir.todo.security;

import ir.todo.model.PasswordHash;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.util.Base64;

/**
 * Salted SHA-256 implementation of {@link PasswordHasher}.
 */
public class Sha256PasswordHasher implements PasswordHasher {
  private static final int SALT_BYTES = 16;
  private static final String SEPARATOR = "$";

  private final SecureRandom secureRandom = new SecureRandom();

  @Override
  public PasswordHash hash(String rawPassword) {
    if (rawPassword == null || rawPassword.isEmpty()) {
      throw new IllegalArgumentException("Password cannot be empty.");
    }
    byte[] salt = new byte[SALT_BYTES];
    secureRandom.nextBytes(salt);
    String saltEncoded = Base64.getEncoder().encodeToString(salt);
    return new PasswordHash(saltEncoded + SEPARATOR + digest(saltEncoded + ":" + rawPassword));
  }

  @Override
  public boolean matches(String rawPassword, PasswordHash storedHash) {
    if (rawPassword == null || storedHash == null) {
      return false;
    }
    String raw = storedHash.getValue();
    int sep = raw.indexOf(SEPARATOR);
    if (sep <= 0) {
      return false;
    }
    String saltEncoded = raw.substring(0, sep);
    String expected = raw.substring(sep + 1);
    String actual = digest(saltEncoded + ":" + rawPassword);
    return MessageDigest.isEqual(
        expected.getBytes(StandardCharsets.UTF_8),
        actual.getBytes(StandardCharsets.UTF_8));
  }

  private String digest(String input) {
    try {
      MessageDigest md = MessageDigest.getInstance("SHA-256");
      return Base64.getEncoder().encodeToString(md.digest(input.getBytes(StandardCharsets.UTF_8)));
    } catch (NoSuchAlgorithmException ex) {
      throw new IllegalStateException("SHA-256 hash algorithm is not available.", ex);
    }
  }
}
