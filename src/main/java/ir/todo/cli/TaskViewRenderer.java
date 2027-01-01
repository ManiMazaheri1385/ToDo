package ir.todo.cli;

import ir.todo.model.*;
import java.util.*;

/**
 * Renders task lists, tasks, and overdue task reports for console output (SRP).
 */
public class TaskViewRenderer {
  private final ConsoleWriter writer;

  /**
   * Creates a renderer writing to the provided output abstraction.
   *
   * @param writer output writer.
   */
  public TaskViewRenderer(ConsoleWriter writer) {
    this.writer = Objects.requireNonNull(writer, "writer");
  }

  /**
   * Renders the user's task list summaries (User Story 5).
   *
   * @param lists summaries to display.
   */
  public void renderListSummaries(List<TaskListSummary> lists) {
    if (lists.isEmpty()) {
      writer.println("You have not created any lists yet.");
      return;
    }
    writer.println("ID | List Name | Remaining Tasks");
    for (TaskListSummary summary : lists) {
      writer.println(String.format(
          "%d | %s | %d", summary.id(), summary.name(), summary.remainingTaskCount()));
    }
  }

  /**
   * Renders tasks inside a single task list (User Story 8).
   *
   * @param tasks tasks to display.
   */
  public void renderTasks(List<Task> tasks) {
    if (tasks.isEmpty()) {
      writer.println("This list is empty.");
      return;
    }
    writer.println("ID | Title | Priority | Due Date | Status");
    for (Task task : tasks) {
      writer.println(String.format(
          "%d | %s | %s | %s | %s",
          task.getId(),
          task.getTitle().getValue(),
          task.getPriority().getDisplayLabel(),
          DueDate.formatDisplay(task.getDueDate()),
          task.getStatus().getDisplayLabel()));
    }
  }

  /**
   * Renders overdue tasks across all user lists (User Story 12).
   *
   * @param overdue ordered overdue task views.
   */
  public void renderOverdueTasks(List<OverdueTaskView> overdue) {
    if (overdue.isEmpty()) {
      writer.println("You have no overdue tasks.");
      return;
    }
    writer.println("ID | List Name | Title | Priority | Due Date");
    for (OverdueTaskView item : overdue) {
      writer.println(String.format(
          "%d | %s | %s | %s | %s",
          item.taskId(),
          item.listName(),
          item.title(),
          item.priority().getDisplayLabel(),
          item.dueDate()));
    }
  }
}
