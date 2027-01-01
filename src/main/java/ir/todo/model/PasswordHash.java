package ir.todo.model;

import java.util.Objects;

/**
 * Value object wrapping a hashed password string.
 */
public final class PasswordHash {
  private final String value;

  /**
   * Creates a password hash value object.
   *
   * @param value the non-blank hashed password representation.
   * @throws IllegalArgumentException if the hash value is null or blank.
   */
  public PasswordHash(String value) {
    if (value == null || value.isBlank()) {
      throw new IllegalArgumentException("Password hash value cannot be blank.");
    }
    this.value = value;
  }

  /**
   * Returns the stored hash string.
   *
   * @return the hashed password value.
   */
  public String getValue() {
    return value;
  }

  @Override
  public boolean equals(Object other) {
    if (this == other) {
      return true;
    }
    if (!(other instanceof PasswordHash that)) {
      return false;
    }
    return value.equals(that.value);
  }

  @Override
  public int hashCode() {
    return Objects.hash(value);
  }

  @Override
  public String toString() {
    return "PasswordHash[REDACTED]";
  }
}
