package ir.todo.model.exception;

/**
 * Raised when a unique constraint (username or list name per user) is violated.
 */
public class DuplicateException extends DomainException {
  private static final long serialVersionUID = 1L;
  /**
   * Creates a duplicate-entity exception with a user-facing message.
   *
   * @param message the conflict description.
   */
  public DuplicateException(String message) {
    super(message);
  }
}
