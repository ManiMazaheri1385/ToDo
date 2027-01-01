package ir.todo.repository;

import ir.todo.model.*;
import java.util.*;

/**
 * Repository contract for persisting and querying {@link TaskList} entities.
 *
 * <p>All lookup methods distinguish empty results ({@link Optional#empty()} or an empty
 * {@link List}) from storage failures ({@link DataAccessException}).
 */
public interface TaskListRepository {
  /**
   * Allocates the next unique task list identifier.
   *
   * @return a strictly positive unique list ID.
   * @throws DataAccessException if the storage backend fails to generate an identifier.
   */
  long nextId();

  /**
   * Persists a new or updated task list entity.
   *
   * @param taskList the non-null task list to store.
   * @return the persisted task list.
   * @throws IllegalArgumentException if {@code taskList} is null.
   * @throws DataAccessException if the storage write fails.
   */
  TaskList save(TaskList taskList);

  /**
   * Finds a task list by its unique identifier.
   *
   * @param id the list identifier.
   * @return an {@link Optional} containing the list when found, or {@link Optional#empty()} when
   *     no matching list exists.
   * @throws DataAccessException if the storage read fails (never used for missing records).
   */
  Optional<TaskList> findById(long id);

  /**
   * Retrieves all task lists owned by a specific user.
   *
   * @param ownerId the owning user identifier.
   * @return a list of matching task lists ordered by ascending ID, or an empty list if the user
   *     has no lists.
   * @throws DataAccessException if the storage query fails (never used for empty results).
   */
  List<TaskList> findAllByOwnerId(long ownerId);

  /**
   * Checks whether the given user already owns a list with the specified name.
   *
   * @param ownerId the owning user identifier.
   * @param name the non-null validated list name.
   * @return true if a matching list exists, false otherwise.
   * @throws IllegalArgumentException if {@code name} is null.
   * @throws DataAccessException if the storage query fails.
   */
  boolean existsByOwnerIdAndName(long ownerId, ListName name);

  /**
   * Removes the task list with the given identifier if present.
   *
   * @param id the list identifier to delete.
   * @return true if a list was removed, false if no list existed with that ID.
   * @throws DataAccessException if the storage delete fails.
   */
  boolean deleteById(long id);
}
