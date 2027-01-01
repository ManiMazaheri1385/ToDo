package ir.todo.model;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Objects;

/**
 * Value object representing an optional Gregorian due date.
 */
public final class DueDate implements Comparable<DueDate> {
  public static final String NO_DUE_DATE_LABEL = "No due date";

  private final LocalDate value;

  /**
   * Creates a due date wrapping an existing Gregorian calendar date.
   *
   * @param value the non-null date value.
   * @throws IllegalArgumentException if value is null.
   */
  public DueDate(LocalDate value) {
    if (value == null) {
      throw new IllegalArgumentException("Due date cannot be null.");
    }
    this.value = value;
  }

  /**
   * Parses and validates a due date that must be today or in the future.
   *
   * @param raw the ISO-8601 Gregorian date string (YYYY-MM-DD).
   * @param today the reference current date.
   * @return the validated due date, or null if the input is blank.
   * @throws IllegalArgumentException if the date is malformed or strictly before today.
   */
  public static DueDate parseOptionalFutureOrToday(String raw, LocalDate today) {
    if (raw == null || raw.strip().isEmpty()) {
      return null;
    }
    LocalDate parsed;
    try {
      parsed = LocalDate.parse(raw.strip());
    } catch (DateTimeParseException ex) {
      throw new IllegalArgumentException(
          "Invalid due date format. Expected Gregorian format: YYYY-MM-DD");
    }
    if (parsed.isBefore(today)) {
      throw new IllegalArgumentException("Due date must be today or later.");
    }
    return new DueDate(parsed);
  }

  /**
   * Returns the underlying Gregorian date.
   *
   * @return the date value.
   */
  public LocalDate getValue() {
    return value;
  }

  /**
   * Checks whether this due date is strictly before the given reference date.
   *
   * @param today the reference current date.
   * @return true if overdue, false otherwise.
   */
  public boolean isBefore(LocalDate today) {
    return value.isBefore(today);
  }

  /**
   * Formats a nullable due date for user-facing display.
   *
   * @param dueDate the due date, possibly null.
   * @return ISO date text or {@value #NO_DUE_DATE_LABEL} when absent.
   */
  public static String formatDisplay(DueDate dueDate) {
    return dueDate == null ? NO_DUE_DATE_LABEL : dueDate.value.toString();
  }

  @Override
  public int compareTo(DueDate other) {
    return this.value.compareTo(other.value);
  }

  @Override
  public boolean equals(Object other) {
    if (this == other) {
      return true;
    }
    if (!(other instanceof DueDate that)) {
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
    return value.toString();
  }
}
