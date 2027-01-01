package ir.todo.service;

import ir.todo.model.*;
import ir.todo.model.exception.*;
import ir.todo.repository.UserRepository;
import ir.todo.security.PasswordHasher;
import ir.todo.service.port.AuthOperations;
import java.time.*;
import java.util.*;

/**
 * Application service responsible for user registration, login, and logout (US1–US3).
 */
public class AuthService implements AuthOperations {
  public static final int MIN_PASSWORD_LENGTH = 8;

  private final UserRepository userRepository;
  private final PasswordHasher passwordHasher;
  private final SessionContext sessionContext;
  private final Clock clock;

  /**
   * Creates an authentication service with injected abstractions (DIP).
   *
   * @param userRepository repository contract for user persistence.
   * @param passwordHasher abstraction for password hashing and verification.
   * @param sessionContext session state holder.
   * @param clock clock for account creation timestamps.
   */
  public AuthService(
      UserRepository userRepository,
      PasswordHasher passwordHasher,
      SessionContext sessionContext,
      Clock clock) {
    this.userRepository = Objects.requireNonNull(userRepository, "userRepository");
    this.passwordHasher = Objects.requireNonNull(passwordHasher, "passwordHasher");
    this.sessionContext = Objects.requireNonNull(sessionContext, "sessionContext");
    this.clock = Objects.requireNonNull(clock, "clock");
  }

  @Override
  public User register(String rawUsername, String rawPassword) {
    Username username;
    try {
      username = new Username(rawUsername);
    } catch (IllegalArgumentException ex) {
      throw new ValidationException(ex.getMessage());
    }
    if (rawPassword == null || rawPassword.isBlank()
        || rawPassword.length() < MIN_PASSWORD_LENGTH) {
      throw new ValidationException("Password must be at least 8 non-whitespace characters long.");
    }
    if (userRepository.existsByUsername(username)) {
      throw new DuplicateException("This username is already registered.");
    }
    PasswordHash hash = passwordHasher.hash(rawPassword);
    User user = new User(userRepository.nextId(), username, hash, LocalDateTime.now(clock));
    return userRepository.save(user);
  }

  @Override
  public User login(String rawUsername, String rawPassword) {
    if (rawUsername == null || rawUsername.strip().isEmpty()
        || rawPassword == null || rawPassword.isEmpty()) {
      throw new AuthenticationException("Invalid username or password.");
    }
    Username username = new Username(rawUsername);
    Optional<User> found = userRepository.findByUsername(username);
    if (found.isEmpty() || !passwordHasher.matches(rawPassword, found.get().getPasswordHash())) {
      throw new AuthenticationException("Invalid username or password.");
    }
    sessionContext.open(found.get());
    return found.get();
  }

  @Override
  public void logout() {
    sessionContext.clear();
  }

  @Override
  public boolean isLoggedIn() {
    return sessionContext.isAuthenticated();
  }

  @Override
  public String getCurrentUsername() {
    return sessionContext.requireCurrentUser().getUsername().getValue();
  }
}
