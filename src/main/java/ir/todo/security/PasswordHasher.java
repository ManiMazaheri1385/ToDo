package ir.todo.security;

import ir.todo.model.PasswordHash;

/**
 * Abstraction for hashing and verifying user passwords (DIP/OCP).
 */
public interface PasswordHasher {
  /**
   * Produces a salted cryptographic hash for the given plain-text password.
   *
   * @param rawPassword the plain-text password to hash.
   * @return the resulting {@link PasswordHash}.
   */
  PasswordHash hash(String rawPassword);

  /**
   * Verifies whether the given plain-text password matches a stored hash.
   *
   * @param rawPassword the plain-text password candidate.
   * @param storedHash the stored hash value object.
   * @return true if the password matches, false otherwise.
   */
  boolean matches(String rawPassword, PasswordHash storedHash);
}
