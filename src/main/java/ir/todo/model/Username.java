package ir.todo.model;

import java.util.Objects;

/**
 * Value object representing a trimmed, non-empty username.
 */
public final class Username {
  private final String value;

  /**
   * Creates a validated username after trimming leading and trailing spaces.
   *
   * @param raw the raw username text.
   * @throws IllegalArgumentException if the username is null or blank after trimming.
   */
  public Username(String raw) {
    if (raw == null || raw.strip().isEmpty()) {
      throw new IllegalArgumentException("Username is required.");
    }
    this.value = raw.strip();
  }

  /**
   * Returns the normalized username text.
   *
   * @return the trimmed username.
   */
  public String getValue() {
    return value;
  }

  @Override
  public boolean equals(Object other) {
    if (this == other) {
      return true;
    }
    if (!(other instanceof Username that)) {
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
    return value;
  }
}
