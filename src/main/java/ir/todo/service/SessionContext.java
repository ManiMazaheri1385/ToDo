package ir.todo.service;

import ir.todo.model.User;
import ir.todo.model.exception.AuthenticationException;
import java.util.Optional;

/**
 * Holds the currently authenticated user session state.
 */
public class SessionContext {
  private User currentUser;

  /**
   * Starts an authenticated session for the given user.
   *
   * @param user the authenticated user.
   */
  public void open(User user) {
    if (user == null) {
      throw new IllegalArgumentException("User cannot be null.");
    }
    this.currentUser = user;
  }

  /**
   * Clears the active session, returning the caller to guest mode.
   */
  public void clear() {
    this.currentUser = null;
  }

  /**
   * Indicates whether a user is currently signed in.
   *
   * @return true if authenticated, false if guest.
   */
  public boolean isAuthenticated() {
    return currentUser != null;
  }

  /**
   * Returns the current authenticated user, if any.
   *
   * @return an {@link Optional} containing the active user or empty in guest mode.
   */
  public Optional<User> getCurrentUser() {
    return Optional.ofNullable(currentUser);
  }

  /**
   * Returns the active user or throws an authentication exception when in guest mode.
   *
   * @return the authenticated user.
   * @throws AuthenticationException if no user is currently signed in.
   */
  public User requireCurrentUser() {
    if (currentUser == null) {
      throw new AuthenticationException(
          "Please login first to perform this operation.");
    }
    return currentUser;
  }
}
