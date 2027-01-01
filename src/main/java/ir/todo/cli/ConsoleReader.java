package ir.todo.cli;

import java.util.Optional;

/**
 * Narrow input abstraction for reading console lines and identifiers (ISP).
 */
public interface ConsoleReader {
  /**
   * Displays a prompt and reads the next line of user input.
   *
   * @param prompt text shown before waiting for input.
   * @return an {@link Optional} containing the entered line, or empty on end-of-stream.
   */
  Optional<String> readLine(String prompt);

  /**
   * Displays a prompt and parses a long identifier from the user's response.
   *
   * @param prompt text shown before waiting for input.
   * @return the parsed numeric identifier.
   * @throws IllegalArgumentException if the entered text is not a valid integer.
   */
  long readLong(String prompt);
}
