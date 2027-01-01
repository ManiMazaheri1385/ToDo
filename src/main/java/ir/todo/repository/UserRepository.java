package ir.todo.repository;

import ir.todo.model.*;
import java.util.Optional;

/**
 * Repository contract for persisting and retrieving {@link User} entities.
 *
 * <p>All lookup methods strictly distinguish between an empty result ({@link Optional#empty()},
 * query succeeded with no match) and a storage failure ({@link DataAccessException}, query could
 * not complete).
 */
public interface UserRepository {
  /**
   * Allocates the next unique user identifier.
   *
   * @return a strictly positive unique user ID.
   * @throws DataAccessException if the storage backend fails to generate an identifier.
   */
  long nextId();

  /**
   * Persists a new or updated user entity.
   *
   * @param user the non-null user to store.
   * @return the persisted user entity.
   * @throws IllegalArgumentException if {@code user} is null.
   * @throws DataAccessException if the storage write fails.
   */
  User save(User user);

  /**
   * Finds a user by unique identifier.
   *
   * @param id the user identifier.
   * @return an {@link Optional} containing the user when found, or {@link Optional#empty()} when
   *     no matching user exists.
   * @throws DataAccessException if the storage read fails (never used for missing records).
   */
  Optional<User> findById(long id);

  /**
   * Finds a user by normalized username.
   *
   * @param username the non-null trimmed username.
   * @return an {@link Optional} containing the user when found, or {@link Optional#empty()} when
   *     no matching username exists.
   * @throws IllegalArgumentException if {@code username} is null.
   * @throws DataAccessException if the storage read fails (never used for missing records).
   */
  Optional<User> findByUsername(Username username);

  /**
   * Checks whether a user with the given normalized username already exists.
   *
   * @param username the non-null trimmed username.
   * @return true if a matching user exists, false otherwise.
   * @throws IllegalArgumentException if {@code username} is null.
   * @throws DataAccessException if the storage query fails.
   */
  boolean existsByUsername(Username username);
}
