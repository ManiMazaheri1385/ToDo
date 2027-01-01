package ir.todo.service.port;

import ir.todo.model.*;
import java.util.List;

/**
 * Narrow client-facing port for task list management use cases (US4–US6, ISP).
 */
public interface TaskListOperations {
  /**
   * Creates a new personal task list (User Story 4).
   *
   * @param rawName requested list name (1 to 40 chars after trim).
   * @return the newly created list.
   */
  TaskList createList(String rawName);

  /**
   * Retrieves the active user's lists with remaining incomplete task counts (User Story 5).
   *
   * @return summaries ordered by ascending list ID.
   */
  List<TaskListSummary> getMyLists();

  /**
   * Deletes an empty list belonging to the active user (User Story 6).
   *
   * @param listId the list identifier to delete.
   */
  void deleteList(long listId);
}
