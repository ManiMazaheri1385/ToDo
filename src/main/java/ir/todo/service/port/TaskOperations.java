package ir.todo.service.port;

import ir.todo.model.*;
import java.util.List;

/**
 * Narrow client-facing port for task management use cases (US7–US12, ISP).
 */
public interface TaskOperations {
  /**
   * Adds a new task to an owned list (User Story 7).
   *
   * @param listId parent list identifier.
   * @param rawTitle task title (1 to 80 chars after trim).
   * @param priority task priority.
   * @param rawDueDate optional ISO Gregorian due date (YYYY-MM-DD).
   * @return the newly created task.
   */
  Task addTask(long listId, String rawTitle, Priority priority, String rawDueDate);

  /**
   * Retrieves all tasks inside an owned list (User Story 8).
   *
   * @param listId parent list identifier.
   * @return tasks ordered by ascending ID.
   */
  List<Task> getTasksInList(long listId);

  /**
   * Atomically edits a pending owned task (User Story 9).
   *
   * @param taskId task identifier.
   * @param rawTitle replacement title.
   * @param priority replacement priority.
   * @param rawDueDate replacement optional due date (blank/null removes it).
   * @return the updated task.
   */
  Task editTask(long taskId, String rawTitle, Priority priority, String rawDueDate);

  /**
   * Changes the completion status of an owned task (User Story 10).
   *
   * @param taskId task identifier.
   * @param newStatus desired target status.
   * @return the updated task.
   */
  Task changeTaskStatus(long taskId, TaskStatus newStatus);

  /**
   * Loads an owned task so the CLI can display details before deletion confirmation (US11).
   *
   * @param taskId task identifier.
   * @return the owned task.
   */
  Task getOwnedTask(long taskId);

  /**
   * Deletes an owned task when explicitly confirmed (User Story 11).
   *
   * @param taskId task identifier.
   * @param confirmed whether the user confirmed deletion.
   * @return true if deleted, false if cancelled.
   */
  boolean deleteTask(long taskId, boolean confirmed);

  /**
   * Retrieves overdue incomplete tasks across all owned lists (User Story 12).
   *
   * @return overdue task views ordered according to the configured sort strategy.
   */
  List<OverdueTaskView> getOverdueTasks();
}
