package ir.todo;

import ir.todo.bootstrap.ApplicationContext;

/**
 * Entry point for the refactored layered Personal To-Do Manager CLI application.
 */
public final class Main {
  private Main() {
  }

  /**
   * Wires the application via {@link ApplicationContext} and launches the CLI.
   *
   * @param args command-line arguments (unused).
   */
  public static void main(String[] args) {
    ApplicationContext.createDefault().getCliApp().start();
  }
}
