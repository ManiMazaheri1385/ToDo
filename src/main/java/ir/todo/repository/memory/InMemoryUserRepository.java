package ir.todo.repository.memory;

import ir.todo.model.*;
import ir.todo.repository.UserRepository;
import java.util.*;

/**
 * In-memory implementation of {@link UserRepository}.
 */
public class InMemoryUserRepository implements UserRepository {
  private final Map<Long, User> storage = new HashMap<>();
  private long sequence = 1;

  @Override
  public long nextId() {
    return sequence++;
  }

  @Override
  public User save(User user) {
    if (user == null) {
      throw new IllegalArgumentException("User cannot be null.");
    }
    storage.put(user.getId(), user);
    return user;
  }

  @Override
  public Optional<User> findById(long id) {
    return Optional.ofNullable(storage.get(id));
  }

  @Override
  public Optional<User> findByUsername(Username username) {
    if (username == null) {
      throw new IllegalArgumentException("Username cannot be null.");
    }
    return storage.values().stream()
        .filter(user -> user.getUsername().equals(username))
        .findFirst();
  }

  @Override
  public boolean existsByUsername(Username username) {
    return findByUsername(username).isPresent();
  }
}
