package ir.todo.cli;

import ir.todo.service.port.AuthOperations;
import java.util.Objects;

/**
 * Top-level CLI coordinator delegating guest and authenticated actions to focused menus (SRP).
 */
public class TodoCliApp {
  private final AuthOperations auth;
  private final AccountMenu accountMenu;
  private final TaskListMenu taskListMenu;
  private final TaskMenu taskMenu;
  private final ConsoleReader reader;
  private final ConsoleWriter writer;

  /**
   * Creates the CLI application shell from narrow collaborator interfaces.
   *
   * @param auth authentication state port.
   * @param accountMenu guest/logout menu handler.
   * @param taskListMenu task list menu handler.
   * @param taskMenu task menu handler.
   * @param reader input reader.
   * @param writer output writer.
   */
  public TodoCliApp(
      AuthOperations auth,
      AccountMenu accountMenu,
      TaskListMenu taskListMenu,
      TaskMenu taskMenu,
      ConsoleReader reader,
      ConsoleWriter writer) {
    this.auth = Objects.requireNonNull(auth, "auth");
    this.accountMenu = Objects.requireNonNull(accountMenu, "accountMenu");
    this.taskListMenu = Objects.requireNonNull(taskListMenu, "taskListMenu");
    this.taskMenu = Objects.requireNonNull(taskMenu, "taskMenu");
    this.reader = Objects.requireNonNull(reader, "reader");
    this.writer = Objects.requireNonNull(writer, "writer");
  }

  /**
   * Starts the interactive command-line loop.
   */
  public void start() {
    writer.println("=== Personal To-Do Manager ===");
    while (true) {
      try {
        if (!auth.isLoggedIn()) {
          if (!accountMenu.handleGuestChoice()) {
            writer.println("Exiting application. Goodbye!");
            return;
          }
        } else {
          handleAuthenticatedMenu();
        }
      } catch (RuntimeException ex) {
        writer.println("Error: " + ex.getMessage());
      }
    }
  }

  private void handleAuthenticatedMenu() {
    writer.println("\n[Active User: " + auth.getCurrentUsername() + "]");
    writer.println("1. Create list");
    writer.println("2. View lists");
    writer.println("3. Delete list");
    writer.println("4. Add task");
    writer.println("5. View tasks in a list");
    writer.println("6. Edit task");
    writer.println("7. Change task status");
    writer.println("8. Delete task");
    writer.println("9. View overdue tasks");
    writer.println("10. Logout");
    var optChoice = reader.readLine("Choice: ");
    if (optChoice.isEmpty()) {
      accountMenu.logout();
      return;
    }
    switch (optChoice.get().trim()) {
      case "1" -> taskListMenu.createList();
      case "2" -> taskListMenu.viewLists();
      case "3" -> taskListMenu.deleteList();
      case "4" -> taskMenu.addTask();
      case "5" -> taskMenu.viewTasksInList();
      case "6" -> taskMenu.editTask();
      case "7" -> taskMenu.changeTaskStatus();
      case "8" -> taskMenu.deleteTask();
      case "9" -> taskMenu.viewOverdueTasks();
      case "10" -> accountMenu.logout();
      default -> writer.println("Invalid option.");
    }
  }
}
