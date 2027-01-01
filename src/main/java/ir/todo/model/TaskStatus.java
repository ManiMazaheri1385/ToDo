package ir.todo.model;

/**
 * Completion states allowed for a task.
 */
public enum TaskStatus {
  PENDING("Pending"),
  COMPLETED("Completed");

  private final String displayLabel;

  TaskStatus(String displayLabel) {
    this.displayLabel = displayLabel;
  }

  /**
   * Returns the display label for this status.
   *
   * @return the display label.
   */
  public String getDisplayLabel() {
    return displayLabel;
  }

  /**
   * Parses a task status from text or numeric code.
   *
   * @param raw the input text.
   * @return the matching status.
   * @throws IllegalArgumentException if the text does not match a valid status.
   */
  public static TaskStatus parse(String raw) {
    if (raw == null) {
      throw new IllegalArgumentException("Invalid status. Allowed values: Pending, Completed");
    }
    String normalized = raw.strip().toUpperCase();
    return switch (normalized) {
      case "PENDING", "TODO", "1" -> PENDING;
      case "COMPLETED", "DONE", "2" -> COMPLETED;
      default -> throw new IllegalArgumentException(
          "Invalid status. Allowed values: Pending, Completed");
    };
  }
}
