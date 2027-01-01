package ir.todo.cli;

import ir.todo.model.*;
import ir.todo.model.exception.BusinessRuleException;
import ir.todo.service.port.TaskOperations;
import java.util.Objects;

/**
 * CLI handler for task management actions (US7–US12, SRP/ISP).
 */
public class TaskMenu {
  private final TaskOperations tasks;
  private final ConsoleReader reader;
  private final ConsoleWriter writer;
  private final TaskViewRenderer renderer;

  /**
   * Creates the task menu using narrow port and I/O interfaces.
   *
   * @param tasks task service port.
   * @param reader input reader.
   * @param writer output writer.
   * @param renderer task renderer.
   */
  public TaskMenu(
      TaskOperations tasks,
      ConsoleReader reader,
      ConsoleWriter writer,
      TaskViewRenderer renderer) {
    this.tasks = Objects.requireNonNull(tasks, "tasks");
    this.reader = Objects.requireNonNull(reader, "reader");
    this.writer = Objects.requireNonNull(writer, "writer");
    this.renderer = Objects.requireNonNull(renderer, "renderer");
  }

  /**
   * Prompts for task fields and adds the task to a list (User Story 7).
   */
  public void addTask() {
    long listId = reader.readLong("List ID: ");
    String title = reader.readLine("Task title (1 to 80 characters): ").orElse("");
    Priority priority = Priority.parse(reader.readLine("Priority (Low / Medium / High): ").orElse(""));
    String due = reader.readLine("Due date (YYYY-MM-DD, leave blank for no due date): ").orElse("");
    Task created = tasks.addTask(listId, title, priority, due);
    writer.println("Task added. ID: " + created.getId());
  }

  /**
   * Displays all tasks belonging to a chosen list (User Story 8).
   */
  public void viewTasksInList() {
    long listId = reader.readLong("List ID: ");
    renderer.renderTasks(tasks.getTasksInList(listId));
  }

  /**
   * Prompts for updated fields and atomically edits a pending task (User Story 9).
   */
  public void editTask() {
    long taskId = reader.readLong("Task ID: ");
    Task existing = tasks.getOwnedTask(taskId);
    if (existing.getStatus() != TaskStatus.PENDING) {
      throw new BusinessRuleException("Only pending tasks can be edited.");
    }
    String title = reader.readLine("New title (1 to 80 characters): ").orElse("");
    Priority priority = Priority.parse(
        reader.readLine("New priority (Low / Medium / High): ").orElse(""));
    String due = reader.readLine("New due date (YYYY-MM-DD, leave blank to remove): ").orElse("");
    tasks.editTask(taskId, title, priority, due);
    writer.println("Task updated successfully.");
  }

  /**
   * Prompts for a new status and updates the task (User Story 10).
   */
  public void changeTaskStatus() {
    long taskId = reader.readLong("Task ID: ");
    tasks.getOwnedTask(taskId);
    TaskStatus newStatus = TaskStatus.parse(
        reader.readLine("New status (Pending / Completed): ").orElse(""));
    tasks.changeTaskStatus(taskId, newStatus);
    writer.println("Task status updated successfully.");
  }

  /**
   * Requests confirmation before deleting a task (User Story 11).
   */
  public void deleteTask() {
    long taskId = reader.readLong("Task ID: ");
    Task task = tasks.getOwnedTask(taskId);
    String answer = reader.readLine(
        "Are you sure you want to delete \"" + task.getTitle().getValue() + "\"? (y/yes): ")
        .orElse("")
        .trim()
        .toLowerCase();
    boolean confirmed = "y".equals(answer) || "yes".equals(answer);
    if (tasks.deleteTask(taskId, confirmed)) {
      writer.println("Task deleted.");
    } else {
      writer.println("Deletion cancelled; task remains in the list.");
    }
  }

  /**
   * Displays overdue incomplete tasks across all user lists (User Story 12).
   */
  public void viewOverdueTasks() {
    renderer.renderOverdueTasks(tasks.getOverdueTasks());
  }
}
