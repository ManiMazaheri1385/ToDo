package ir.todo.model.exception;

/**
 * Raised when a requested list or task does not exist or belongs to another user.
 *
 * <p>Always exposes the exact message {@value #MESSAGE} required by the shared constraint
 * across user stories 4 through 12 so resource ownership is never leaked.
 */
public class NotFoundException extends DomainException {
  private static final long serialVersionUID = 1L;
  public static final String MESSAGE = "Item not found";

  /**
   * Creates a not-found exception with the standardized message.
   */
  public NotFoundException() {
    super(MESSAGE);
  }
}
