package ir.todo.model;

/**
 * Immutable summary view of a task list and its remaining incomplete tasks.
 *
 * @param id the list identifier.
 * @param name the list name.
 * @param remainingTaskCount the number of incomplete tasks in the list.
 */
public record TaskListSummary(long id, String name, int remainingTaskCount) {
}
