package ir.todo.cli;

import java.util.*;

/**
 * Standard-stream implementation of {@link ConsoleReader} and {@link ConsoleWriter}.
 */
public class ConsoleIo implements ConsoleReader, ConsoleWriter {
  private final Scanner scanner;

  /**
   * Creates a console I/O wrapper around the provided scanner.
   *
   * @param scanner the input scanner reading from standard input or a test stream.
   */
  public ConsoleIo(Scanner scanner) {
    this.scanner = Objects.requireNonNull(scanner, "scanner");
  }

  @Override
  public Optional<String> readLine(String prompt) {
    System.out.print(prompt);
    if (!scanner.hasNextLine()) {
      return Optional.empty();
    }
    return Optional.of(scanner.nextLine());
  }

  @Override
  public long readLong(String prompt) {
    String raw = readLine(prompt).orElse("").strip();
    try {
      return Long.parseLong(raw);
    } catch (NumberFormatException ex) {
      throw new IllegalArgumentException("ID must be a valid integer.");
    }
  }

  @Override
  public void println(String message) {
    System.out.println(message);
  }
}
