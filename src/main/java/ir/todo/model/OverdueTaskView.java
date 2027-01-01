package ir.todo.model;

import java.time.LocalDate;

/**
 * Immutable view representing an overdue task together with its owning list name.
 *
 * @param taskId the task identifier.
 * @param listName the parent task list name.
 * @param title the task title.
 * @param priority the task priority.
 * @param dueDate the past due date.
 */
public record OverdueTaskView(
    long taskId,
    String listName,
    String title,
    Priority priority,
    LocalDate dueDate) {
}
