package ir.todo.repository;

/**
 * Raised when a persistence or data-access operation fails to complete.
 *
 * <p>Repository lookup contracts explicitly distinguish this error (operation could not finish)
 * from an empty result ({@code Optional.empty()} or an empty list, meaning the query completed
 * normally and found no matching records).
 */
public class DataAccessException extends RuntimeException {
  private static final long serialVersionUID = 1L;
  /**
   * Creates a data-access exception with a descriptive message and optional cause.
   *
   * @param message the error description.
   * @param cause the underlying storage failure cause.
   */
  public DataAccessException(String message, Throwable cause) {
    super(message, cause);
  }

  /**
   * Creates a data-access exception with a descriptive message.
   *
   * @param message the error description.
   */
  public DataAccessException(String message) {
    super(message);
  }
}
