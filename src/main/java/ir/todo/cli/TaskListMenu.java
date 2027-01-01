package ir.todo.cli;

import ir.todo.model.TaskList;
import ir.todo.service.port.TaskListOperations;
import java.util.Objects;

/**
 * CLI handler for task list management actions (US4–US6, SRP/ISP).
 */
public class TaskListMenu {
  private final TaskListOperations lists;
  private final ConsoleReader reader;
  private final ConsoleWriter writer;
  private final TaskViewRenderer renderer;

  /**
   * Creates the task list menu using narrow port and I/O interfaces.
   *
   * @param lists task list service port.
   * @param reader input reader.
   * @param writer output writer.
   * @param renderer summary renderer.
   */
  public TaskListMenu(
      TaskListOperations lists,
      ConsoleReader reader,
      ConsoleWriter writer,
      TaskViewRenderer renderer) {
    this.lists = Objects.requireNonNull(lists, "lists");
    this.reader = Objects.requireNonNull(reader, "reader");
    this.writer = Objects.requireNonNull(writer, "writer");
    this.renderer = Objects.requireNonNull(renderer, "renderer");
  }

  /**
   * Prompts for a new list name and creates the list (User Story 4).
   */
  public void createList() {
    String rawName = reader.readLine("List name (1 to 40 characters): ").orElse("");
    TaskList created = lists.createList(rawName);
    writer.println("List created. ID: " + created.getId() + " | Name: " + created.getName());
  }

  /**
   * Displays all task lists owned by the active user (User Story 5).
   */
  public void viewLists() {
    renderer.renderListSummaries(lists.getMyLists());
  }

  /**
   * Prompts for a list identifier and attempts deletion (User Story 6).
   */
  public void deleteList() {
    long listId = reader.readLong("List ID: ");
    lists.deleteList(listId);
    writer.println("List deleted successfully.");
  }
}
