package ir.todo;

import ir.todo.cli.TodoCli;
import ir.todo.service.TodoService;
import java.util.Scanner;

/**
 * Entry point for the initial version of the Personal To-Do Manager CLI application.
 */
public final class Main {
  private Main() {
  }

  /**
   * Bootstraps and launches the CLI application.
   *
   * @param args command-line arguments (unused).
   */
  public static void main(String[] args) {
    TodoService service = new TodoService();
    Scanner scanner = new Scanner(System.in);
    TodoCli cli = new TodoCli(service, scanner);
    cli.start();
  }
}
