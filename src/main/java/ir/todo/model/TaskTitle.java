package ir.todo.model;

import java.util.Objects;

/**
 * Value object representing a validated task title (1 to 80 characters after trimming).
 */
public final class TaskTitle {
  public static final int MIN_LENGTH = 1;
  public static final int MAX_LENGTH = 80;

  private final String value;

  /**
   * Creates a validated task title after trimming leading and trailing whitespace.
   *
   * @param raw the raw task title.
   * @throws IllegalArgumentException if the trimmed length is outside 1 to 80 characters.
   */
  public TaskTitle(String raw) {
    String trimmed = raw == null ? "" : raw.strip();
    if (trimmed.length() < MIN_LENGTH || trimmed.length() > MAX_LENGTH) {
      throw new IllegalArgumentException("Task title must be between 1 and 80 characters.");
    }
    this.value = trimmed;
  }

  /**
   * Returns the trimmed task title.
   *
   * @return the validated title.
   */
  public String getValue() {
    return value;
  }

  @Override
  public boolean equals(Object other) {
    if (this == other) {
      return true;
    }
    if (!(other instanceof TaskTitle that)) {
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
