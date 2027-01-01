package ir.todo.model.exception;

/**
 * Base runtime exception for domain rule violations.
 */
public class DomainException extends RuntimeException {
  private static final long serialVersionUID = 1L;
  /**
   * Creates a domain exception with a user-facing Persian message.
   *
   * @param message the error description.
   */
  public DomainException(String message) {
    super(message);
  }
}
