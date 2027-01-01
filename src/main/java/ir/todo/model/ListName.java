package ir.todo.model;

import java.util.Objects;

/**
 * Value object representing a validated task list name (1 to 40 characters after trimming).
 */
public final class ListName {
  public static final int MIN_LENGTH = 1;
  public static final int MAX_LENGTH = 40;

  private final String value;

  /**
   * Creates a validated list name after trimming leading and trailing whitespace.
   *
   * @param raw the raw list name.
   * @throws IllegalArgumentException if the trimmed length is outside 1 to 40 characters.
   */
  public ListName(String raw) {
    String trimmed = raw == null ? "" : raw.strip();
    if (trimmed.length() < MIN_LENGTH || trimmed.length() > MAX_LENGTH) {
      throw new IllegalArgumentException("List name must be between 1 and 40 characters.");
    }
    this.value = trimmed;
  }

  /**
   * Returns the trimmed list name.
   *
   * @return the validated list name.
   */
  public String getValue() {
    return value;
  }

  @Override
  public boolean equals(Object other) {
    if (this == other) {
      return true;
    }
    if (!(other instanceof ListName that)) {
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
