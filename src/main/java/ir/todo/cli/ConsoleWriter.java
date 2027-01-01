package ir.todo.cli;

/**
 * Narrow output abstraction for writing messages to the user (ISP).
 */
public interface ConsoleWriter {
  /**
   * Prints a single line of text to the user output stream.
   *
   * @param message the text to print.
   */
  void println(String message);
}
