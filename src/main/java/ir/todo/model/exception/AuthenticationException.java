package ir.todo.model.exception;

/**
 * Raised when authentication fails or an operation requires an active login session.
 */
public class AuthenticationException extends DomainException {
  private static final long serialVersionUID = 1L;
  /**
   * Creates an authentication exception with a user-facing message.
   *
   * @param message the authentication error description.
   */
  public AuthenticationException(String message) {
    super(message);
  }
}
