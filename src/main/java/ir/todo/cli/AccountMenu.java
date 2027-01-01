package ir.todo.cli;

import ir.todo.service.port.AuthOperations;
import java.util.Objects;

/**
 * CLI handler for guest registration, login, and logout actions (US1–US3, SRP/ISP).
 */
public class AccountMenu {
  private final AuthOperations auth;
  private final ConsoleReader reader;
  private final ConsoleWriter writer;

  /**
   * Creates the account menu using narrow port and I/O interfaces.
   *
   * @param auth authentication service port.
   * @param reader input reader.
   * @param writer output writer.
   */
  public AccountMenu(AuthOperations auth, ConsoleReader reader, ConsoleWriter writer) {
    this.auth = Objects.requireNonNull(auth, "auth");
    this.reader = Objects.requireNonNull(reader, "reader");
    this.writer = Objects.requireNonNull(writer, "writer");
  }

  /**
   * Displays the guest menu and handles one user choice.
   *
   * @return false if the user chooses to exit the program or input ends.
   */
  public boolean handleGuestChoice() {
    writer.println("\n[Status: Guest]");
    writer.println("1. Register");
    writer.println("2. Login");
    writer.println("0. Exit");
    var optChoice = reader.readLine("Choice: ");
    if (optChoice.isEmpty()) {
      return false;
    }
    String choice = optChoice.get().trim();
    switch (choice) {
      case "1" -> register();
      case "2" -> login();
      case "0" -> {
        return false;
      }
      default -> writer.println("Invalid option.");
    }
    return true;
  }

  /**
   * Performs logout and prints confirmation (User Story 3).
   */
  public void logout() {
    auth.logout();
    writer.println("You have been logged out.");
  }

  private void register() {
    String username = reader.readLine("Username: ").orElse("");
    String password = reader.readLine("Password (at least 8 characters): ").orElse("");
    auth.register(username, password);
    writer.println("Registration successful.");
  }

  private void login() {
    String username = reader.readLine("Username: ").orElse("");
    String password = reader.readLine("Password: ").orElse("");
    auth.login(username, password);
    writer.println("Login successful. Welcome, " + auth.getCurrentUsername() + "!");
  }
}
