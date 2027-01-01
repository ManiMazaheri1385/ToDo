package ir.todo.repository;

import ir.todo.model.Task;
import java.util.*;

/**
 * Repository contract for persisting and querying {@link Task} entities.
 *
 * <p>All lookup methods distinguish empty results ({@link Optional#empty()} or an empty
 * {@link List}) from storage failures ({@link DataAccessException}).
 */
public interface TaskRepository {
  /**
   * Allocates the next unique task identifier.
   *
   * @return a strictly positive unique task ID.
   * @throws DataAccessException if the storage backend fails to generate an identifier.
   */
  long nextId();

  /**
   * Persists a new or updated task entity.
   *
   * @param task the non-null task to store.
   * @return the persisted task.
   * @throws IllegalArgumentException if {@code task} is null.
   * @throws DataAccessException if the storage write fails.
   */
  Task save(Task task);

  /**
   * Finds a task by its unique identifier.
   *
   * @param id the task identifier.
   * @return an {@link Optional} containing the task when found, or {@link Optional#empty()} when
   *     no matching task exists.
   * @throws DataAccessException if the storage read fails (never used for missing records).
   */
  Optional<Task> findById(long id);

  /**
   * Retrieves all tasks belonging to a specific list.
   *
   * @param listId the parent task list identifier.
   * @return tasks ordered by ascending ID, or an empty list if the list contains no tasks.
   * @throws DataAccessException if the storage query fails (never used for empty results).
   */
  List<Task> findAllByListId(long listId);

  /**
   * Retrieves all tasks belonging to any of the provided list identifiers.
   *
   * @param listIds non-null set of parent list identifiers.
   * @return matching tasks, or an empty list if none exist or {@code listIds} is empty.
   * @throws IllegalArgumentException if {@code listIds} is null.
   * @throws DataAccessException if the storage query fails (never used for empty results).
   */
  List<Task> findAllByListIds(Set<Long> listIds);

  /**
   * Counts all tasks (both pending and completed) inside the specified list.
   *
   * @param listId the parent task list identifier.
   * @return the non-negative total number of tasks in that list.
   * @throws DataAccessException if the storage query fails.
   */
  int countByListId(long listId);

  /**
   * Counts only incomplete ({@code PENDING}) tasks inside the specified list.
   *
   * @param listId the parent task list identifier.
   * @return the non-negative count of incomplete tasks.
   * @throws DataAccessException if the storage query fails.
   */
  int countIncompleteByListId(long listId);

  /**
   * Removes the task with the given identifier if present.
   *
   * @param id the task identifier to delete.
   * @return true if a task was removed, false if no task existed with that ID.
   * @throws DataAccessException if the storage delete fails.
   */
  boolean deleteById(long id);
}
