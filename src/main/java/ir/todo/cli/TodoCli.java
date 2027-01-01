package ir.todo.cli;

import ir.todo.model.*;
import ir.todo.service.TodoService;
import java.util.*;

/**
 * Initial command-line interface interacting directly with {@link TodoService}.
 */
public class TodoCli {
  private final TodoService todoService;
  private final Scanner scanner;

  /**
   * Creates the CLI bound to the given service and input stream.
   *
   * @param todoService the application service.
   * @param scanner the console input scanner.
   */
  public TodoCli(TodoService todoService, Scanner scanner) {
    this.todoService = todoService;
    this.scanner = scanner;
  }

  /**
   * Runs the interactive CLI loop until the user exits.
   */
  public void start() {
    System.out.println("=== Personal To-Do Manager ===");
    while (true) {
      if (!todoService.isLoggedIn()) {
        if (!handleGuestMenu()) {
          System.out.println("Exiting application. Goodbye!");
          return;
        }
      } else {
        handleUserMenu();
      }
    }
  }

  private boolean handleGuestMenu() {
    System.out.println("\n[Status: Guest]");
    System.out.println("1. Register");
    System.out.println("2. Login");
    System.out.println("0. Exit");
    System.out.print("Choice: ");
    if (!scanner.hasNextLine()) {
      return false;
    }
    String choice = scanner.nextLine().trim();
    try {
      switch (choice) {
        case "1" -> {
          System.out.print("Username: ");
          String username = scanner.nextLine();
          System.out.print("Password (at least 8 characters): ");
          String password = scanner.nextLine();
          todoService.register(username, password);
          System.out.println("Registration successful.");
        }
        case "2" -> {
          System.out.print("Username: ");
          String username = scanner.nextLine();
          System.out.print("Password: ");
          String password = scanner.nextLine();
          todoService.login(username, password);
          System.out.println("Login successful. Welcome, " + todoService.getCurrentUsername() + "!");
        }
        case "0" -> {
          return false;
        }
        default -> System.out.println("Invalid option.");
      }
    } catch (RuntimeException ex) {
      System.out.println("Error: " + ex.getMessage());
    }
    return true;
  }

  private void handleUserMenu() {
    System.out.println("\n[Active User: " + todoService.getCurrentUsername() + "]");
    System.out.println("1. Create list");
    System.out.println("2. View lists");
    System.out.println("3. Delete list");
    System.out.println("4. Add task");
    System.out.println("5. View tasks in a list");
    System.out.println("6. Edit task");
    System.out.println("7. Change task status");
    System.out.println("8. Delete task");
    System.out.println("9. View overdue tasks");
    System.out.println("10. Logout");
    System.out.print("Choice: ");
    if (!scanner.hasNextLine()) {
      todoService.logout();
      return;
    }
    String choice = scanner.nextLine().trim();
    try {
      switch (choice) {
        case "1" -> handleCreateList();
        case "2" -> handleViewLists();
        case "3" -> handleDeleteList();
        case "4" -> handleAddTask();
        case "5" -> handleViewTasks();
        case "6" -> handleEditTask();
        case "7" -> handleChangeTaskStatus();
        case "8" -> handleDeleteTask();
        case "9" -> handleViewOverdueTasks();
        case "10" -> {
          todoService.logout();
          System.out.println("You have been logged out.");
        }
        default -> System.out.println("Invalid option.");
      }
    } catch (RuntimeException ex) {
      System.out.println("Error: " + ex.getMessage());
    }
  }

  private void handleCreateList() {
    System.out.print("List name (1 to 40 characters): ");
    TaskList list = todoService.createList(scanner.nextLine());
    System.out.println("List created. ID: " + list.getId() + " | Name: " + list.getName());
  }

  private void handleViewLists() {
    List<TaskListSummary> lists = todoService.getMyLists();
    if (lists.isEmpty()) {
      System.out.println("You have not created any lists yet.");
      return;
    }
    System.out.println("ID | List Name | Remaining Tasks");
    for (TaskListSummary summary : lists) {
      System.out.printf("%d | %s | %d%n",
          summary.id(), summary.name(), summary.remainingTaskCount());
    }
  }

  private void handleDeleteList() {
    long listId = readLong("List ID: ");
    todoService.deleteList(listId);
    System.out.println("List deleted successfully.");
  }

  private void handleAddTask() {
    long listId = readLong("List ID: ");
    System.out.print("Task title (1 to 80 characters): ");
    String title = scanner.nextLine();
    System.out.print("Priority (Low / Medium / High): ");
    Priority priority = Priority.parse(scanner.nextLine());
    System.out.print("Due date (YYYY-MM-DD, leave blank for no due date): ");
    String due = scanner.nextLine();
    Task task = todoService.addTask(listId, title, priority, due);
    System.out.println("Task added. ID: " + task.getId());
  }

  private void handleViewTasks() {
    long listId = readLong("List ID: ");
    List<Task> tasks = todoService.getTasksInList(listId);
    if (tasks.isEmpty()) {
      System.out.println("This list is empty.");
      return;
    }
    System.out.println("ID | Title | Priority | Due Date | Status");
    for (Task task : tasks) {
      System.out.printf("%d | %s | %s | %s | %s%n",
          task.getId(),
          task.getTitle().getValue(),
          task.getPriority().getDisplayLabel(),
          DueDate.formatDisplay(task.getDueDate()),
          task.getStatus().getDisplayLabel());
    }
  }

  private void handleEditTask() {
    long taskId = readLong("Task ID: ");
    System.out.print("New title (1 to 80 characters): ");
    String title = scanner.nextLine();
    System.out.print("New priority (Low / Medium / High): ");
    Priority priority = Priority.parse(scanner.nextLine());
    System.out.print("New due date (YYYY-MM-DD, leave blank to remove): ");
    String due = scanner.nextLine();
    todoService.editTask(taskId, title, priority, due);
    System.out.println("Task updated successfully.");
  }

  private void handleChangeTaskStatus() {
    long taskId = readLong("Task ID: ");
    System.out.print("New status (Pending / Completed): ");
    TaskStatus status = TaskStatus.parse(scanner.nextLine());
    todoService.changeTaskStatus(taskId, status);
    System.out.println("Task status updated successfully.");
  }

  private void handleDeleteTask() {
    long taskId = readLong("Task ID: ");
    Task task = todoService.getOwnedTask(taskId);
    System.out.print(
        "Are you sure you want to delete \"" + task.getTitle().getValue() + "\"? (y/yes): ");
    String answer = scanner.nextLine().trim().toLowerCase();
    boolean confirmed = "y".equals(answer) || "yes".equals(answer);
    if (todoService.deleteTask(taskId, confirmed)) {
      System.out.println("Task deleted.");
    } else {
      System.out.println("Deletion cancelled; task remains in the list.");
    }
  }

  private void handleViewOverdueTasks() {
    List<OverdueTaskView> overdue = todoService.getOverdueTasks();
    if (overdue.isEmpty()) {
      System.out.println("You have no overdue tasks.");
      return;
    }
    System.out.println("ID | List Name | Title | Priority | Due Date");
    for (OverdueTaskView item : overdue) {
      System.out.printf("%d | %s | %s | %s | %s%n",
          item.taskId(),
          item.listName(),
          item.title(),
          item.priority().getDisplayLabel(),
          item.dueDate());
    }
  }

  private long readLong(String prompt) {
    System.out.print(prompt);
    String raw = scanner.nextLine().trim();
    try {
      return Long.parseLong(raw);
    } catch (NumberFormatException ex) {
      throw new IllegalArgumentException("ID must be a valid integer.");
    }
  }
}
