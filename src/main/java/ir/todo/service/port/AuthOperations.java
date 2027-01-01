package ir.todo.service.port;

import ir.todo.model.User;

/**
 * Narrow client-facing port for account authentication use cases (US1–US3, ISP).
 */
public interface AuthOperations {
  /**
   * Registers a new account (User Story 1).
   *
   * @param rawUsername requested username.
   * @param rawPassword requested password (at least 8 characters).
   * @return the registered user.
   */
  User register(String rawUsername, String rawPassword);

  /**
   * Signs into an existing account (User Story 2).
   *
   * @param rawUsername username.
   * @param rawPassword plain-text password.
   * @return the authenticated user.
   */
  User login(String rawUsername, String rawPassword);

  /**
   * Signs out of the active account (User Story 3).
   */
  void logout();

  /**
   * Checks whether a user is currently authenticated.
   *
   * @return true when signed in, false when guest.
   */
  boolean isLoggedIn();

  /**
   * Returns the active user's username.
   *
   * @return the signed-in username.
   */
  String getCurrentUsername();
}
