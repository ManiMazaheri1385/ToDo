package ir.todo.bootstrap;

import ir.todo.cli.*;
import ir.todo.repository.*;
import ir.todo.repository.memory.*;
import ir.todo.security.*;
import ir.todo.service.*;
import ir.todo.service.port.*;
import ir.todo.service.strategy.*;
import java.time.Clock;
import java.util.Scanner;

/**
 * Composition root wiring repositories, services, strategies, and CLI components (DIP).
 */
public final class ApplicationContext {
  private final AuthOperations authService;
  private final TaskListOperations taskListService;
  private final TaskOperations taskService;
  private final TodoCliApp cliApp;

  private ApplicationContext(
      AuthOperations authService,
      TaskListOperations taskListService,
      TaskOperations taskService,
      TodoCliApp cliApp) {
    this.authService = authService;
    this.taskListService = taskListService;
    this.taskService = taskService;
    this.cliApp = cliApp;
  }

  /**
   * Builds the default production application context using in-memory repositories.
   *
   * @return the wired application context.
   */
  public static ApplicationContext createDefault() {
    return create(Clock.systemDefaultZone(), new Scanner(System.in));
  }

  /**
   * Builds an application context with explicit clock and input stream for deterministic testing.
   *
   * @param clock clock used for dates and timestamps.
   * @param scanner console input scanner.
   * @return the wired application context.
   */
  public static ApplicationContext create(Clock clock, Scanner scanner) {
    UserRepository userRepository = new InMemoryUserRepository();
    TaskListRepository taskListRepository = new InMemoryTaskListRepository();
    TaskRepository taskRepository = new InMemoryTaskRepository();

    PasswordHasher passwordHasher = new Sha256PasswordHasher();
    SessionContext sessionContext = new SessionContext();
    OverdueTaskSortStrategy sortStrategy = new DueDateThenIdSortStrategy();

    AuthOperations auth = new AuthService(userRepository, passwordHasher, sessionContext, clock);
    TaskListOperations lists = new TaskListService(
        taskListRepository, taskRepository, sessionContext, clock);
    TaskOperations tasks = new TaskService(
        taskListRepository, taskRepository, sortStrategy, sessionContext, clock);

    ConsoleIo consoleIo = new ConsoleIo(scanner);
    TaskViewRenderer renderer = new TaskViewRenderer(consoleIo);
    AccountMenu accountMenu = new AccountMenu(auth, consoleIo, consoleIo);
    TaskListMenu taskListMenu = new TaskListMenu(lists, consoleIo, consoleIo, renderer);
    TaskMenu taskMenu = new TaskMenu(tasks, consoleIo, consoleIo, renderer);
    TodoCliApp cli = new TodoCliApp(
        auth, accountMenu, taskListMenu, taskMenu, consoleIo, consoleIo);

    return new ApplicationContext(auth, lists, tasks, cli);
  }

  public AuthOperations getAuthService() {
    return authService;
  }

  public TaskListOperations getTaskListService() {
    return taskListService;
  }

  public TaskOperations getTaskService() {
    return taskService;
  }

  public TodoCliApp getCliApp() {
    return cliApp;
  }
}
