package ir.todo.model;

import java.time.LocalDateTime;

/**
 * Entity representing a registered user account.
 */
public class User {
  private final long id;
  private final Username username;
  private final PasswordHash passwordHash;
  private final LocalDateTime createdAt;

  /**
   * Creates a new user entity.
   *
   * @param id the unique user identifier.
   * @param username the validated, trimmed username.
   * @param passwordHash the hashed password value object.
   * @param createdAt the account creation timestamp.
   */
  public User(long id, Username username, PasswordHash passwordHash, LocalDateTime createdAt) {
    if (username == null || passwordHash == null || createdAt == null) {
      throw new IllegalArgumentException("User details are incomplete.");
    }
    this.id = id;
    this.username = username;
    this.passwordHash = passwordHash;
    this.createdAt = createdAt;
  }

  public long getId() {
    return id;
  }

  public Username getUsername() {
    return username;
  }

  public PasswordHash getPasswordHash() {
    return passwordHash;
  }

  public LocalDateTime getCreatedAt() {
    return createdAt;
  }
}
