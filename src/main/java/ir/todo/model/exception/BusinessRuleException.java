package ir.todo.model.exception;

/**
 * Raised when a valid request violates a domain state or business rule.
 */
public class BusinessRuleException extends DomainException {
  private static final long serialVersionUID = 1L;
  /**
   * Creates a business-rule exception with a user-facing message.
   *
   * @param message the business rule violation message.
   */
  public BusinessRuleException(String message) {
    super(message);
  }
}
