package ir.todo.model;

/**
 * Priority levels allowed for a task.
 */
public enum Priority {
  LOW("Low"),
  MEDIUM("Medium"),
  HIGH("High");

  private final String displayLabel;

  Priority(String displayLabel) {
    this.displayLabel = displayLabel;
  }

  /**
   * Returns the display label for this priority level.
   *
   * @return the display label.
   */
  public String getDisplayLabel() {
    return displayLabel;
  }

  /**
   * Parses a priority from text or numeric code.
   *
   * @param raw the input text.
   * @return the matching priority.
   * @throws IllegalArgumentException if the text does not match a valid priority.
   */
  public static Priority parse(String raw) {
    if (raw == null) {
      throw new IllegalArgumentException("Invalid priority. Allowed values: Low, Medium, High");
    }
    String normalized = raw.strip().toUpperCase();
    return switch (normalized) {
      case "LOW", "1" -> LOW;
      case "MEDIUM", "2" -> MEDIUM;
      case "HIGH", "3" -> HIGH;
      default -> throw new IllegalArgumentException(
          "Invalid priority. Allowed values: Low, Medium, High");
    };
  }
}
