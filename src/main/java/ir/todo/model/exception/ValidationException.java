package ir.todo.model.exception;

/**
 * Raised when user input violates domain validation rules.
 */
public class ValidationException extends DomainException {
  private static final long serialVersionUID = 1L;
  /**
   * Creates a validation exception with a user-facing message.
   *
   * @param message the validation error description.
   */
  public ValidationException(String message) {
    super(message);
  }
}
