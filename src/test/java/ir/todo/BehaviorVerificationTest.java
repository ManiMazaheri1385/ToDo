package ir.todo;

import ir.todo.cli.*;
import ir.todo.model.*;
import ir.todo.model.exception.*;
import ir.todo.repository.*;
import ir.todo.repository.memory.*;
import ir.todo.security.Sha256PasswordHasher;
import ir.todo.service.*;
import ir.todo.service.strategy.DueDateThenIdSortStrategy;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.time.*;
import java.util.*;

/**
 * Behavioral parity and repository contract verification suite for v2-refactored.
 */
public final class BehaviorVerificationTest {
  private static int passed = 0;

  private BehaviorVerificationTest() {
  }

  public static void main(String[] args) {
    verifyAllTwelveUserStories();
    verifyEdgeCasesAndCliHelpers();
    verifyRepositoryContractsEmptyVsError();
    System.out.println("V2 VERIFICATION PASSED: " + passed + " assertions OK.");
  }

  private static void verifyAllTwelveUserStories() {
    LocalDate today = LocalDate.of(2026, 6, 1);
    Clock fixedStart = Clock.fixed(today.atStartOfDay().toInstant(ZoneOffset.UTC), ZoneOffset.UTC);

    UserRepository userRepo = new InMemoryUserRepository();
    TaskListRepository listRepo = new InMemoryTaskListRepository();
    TaskRepository taskRepo = new InMemoryTaskRepository();
    SessionContext session = new SessionContext();

    AuthService auth = new AuthService(userRepo, new Sha256PasswordHasher(), session, fixedStart);
    TaskListService lists = new TaskListService(listRepo, taskRepo, session, fixedStart);
    TaskService tasks = new TaskService(
        listRepo, taskRepo, new DueDateThenIdSortStrategy(), session, fixedStart);

    // US1: Register
    User ali = auth.register("  ali  ", "password123");
    assertEqual("ali", ali.getUsername().getValue(), "US1 trim username");
    assertTrue(!ali.getPasswordHash().getValue().equals("password123"), "US1 password hashed");
    assertThrowsType(() -> auth.register("   ", "password123"),
        ValidationException.class, "US1 blank username rejected");
    assertThrowsType(() -> auth.register("ali", "password123"),
        DuplicateException.class, "US1 duplicate username rejected");
    assertThrowsType(() -> auth.register("sara", "short"),
        ValidationException.class, "US1 short password rejected");
    auth.register("sara", "securePass1");

    // US2: Login
    assertThrowsType(() -> auth.login("ali", "wrongpass"),
        AuthenticationException.class, "US2 wrong password rejected");
    assertTrue(!auth.isLoggedIn(), "US2 failed login stays guest");
    auth.login("  ali  ", "password123");
    assertTrue(auth.isLoggedIn(), "US2 valid login succeeds");

    // US3: Logout blocks US4-US12
    auth.logout();
    assertTrue(!auth.isLoggedIn(), "US3 logout clears session");
    assertThrowsType(() -> lists.createList("Work"),
        AuthenticationException.class, "US3 US4 blocked after logout");
    assertThrowsType(lists::getMyLists,
        AuthenticationException.class, "US3 US5 blocked after logout");
    assertThrowsType(() -> lists.deleteList(1),
        AuthenticationException.class, "US3 US6 blocked after logout");
    assertThrowsType(() -> tasks.addTask(1, "T", Priority.HIGH, null),
        AuthenticationException.class, "US3 US7 blocked after logout");
    assertThrowsType(() -> tasks.getTasksInList(1),
        AuthenticationException.class, "US3 US8 blocked after logout");
    assertThrowsType(() -> tasks.editTask(1, "T", Priority.LOW, null),
        AuthenticationException.class, "US3 US9 blocked after logout");
    assertThrowsType(() -> tasks.changeTaskStatus(1, TaskStatus.COMPLETED),
        AuthenticationException.class, "US3 US10 blocked after logout");
    assertThrowsType(() -> tasks.deleteTask(1, true),
        AuthenticationException.class, "US3 US11 blocked after logout");
    assertThrowsType(tasks::getOverdueTasks,
        AuthenticationException.class, "US3 US12 blocked after logout");

    // US4 & US5: Lists
    auth.login("ali", "password123");
    assertTrue(lists.getMyLists().isEmpty(), "US5 empty collection when no lists");
    TaskList work = lists.createList("  Work  ");
    TaskList home = lists.createList("Home");
    assertEqual("Work", work.getName().getValue(), "US4 list name trimmed");
    assertThrowsType(() -> lists.createList("Work"),
        DuplicateException.class, "US4 duplicate list name rejected");
    assertThrowsType(() -> lists.createList(" "),
        ValidationException.class, "US4 blank list name rejected");
    assertThrowsType(() -> lists.createList("x".repeat(41)),
        ValidationException.class, "US4 over 40 chars list name rejected");

    // US7: Add Task
    Task t1 = tasks.addTask(work.getId(), "  Finish report  ", Priority.HIGH, "2026-06-05");
    Task t2 = tasks.addTask(work.getId(), "Finish report", Priority.LOW, "");
    assertEqual("Finish report", t1.getTitle().getValue(), "US7 trim title");
    assertEqual(TaskStatus.PENDING, t1.getStatus(), "US7 initial status PENDING");
    assertEqual("No due date", DueDate.formatDisplay(t2.getDueDate()), "US8 no due date label");
    assertEqual(2, lists.getMyLists().get(0).remainingTaskCount(), "US5 incomplete count");
    assertEqual(0, lists.getMyLists().get(1).remainingTaskCount(), "US5 empty list count 0");
    assertThrowsType(() -> tasks.addTask(work.getId(), "x".repeat(81), Priority.LOW, null),
        ValidationException.class, "US7 title > 80 rejected");
    assertThrowsType(() -> tasks.addTask(work.getId(), "Bad date", Priority.LOW, "2026-05-31"),
        ValidationException.class, "US7 past due date rejected");
    assertThrowsType(() -> tasks.addTask(work.getId(), "Invalid", Priority.LOW, "not-a-date"),
        ValidationException.class, "US7 invalid date format rejected");

    // US8: View tasks
    assertEqual(2, tasks.getTasksInList(work.getId()).size(), "US8 returns tasks in list");
    assertTrue(tasks.getTasksInList(home.getId()).isEmpty(), "US8 empty list returns empty");

    // US9: Atomic edit
    assertThrowsType(() -> tasks.editTask(t1.getId(), "Valid new title", Priority.MEDIUM, "2020-01-01"),
        ValidationException.class, "US9 invalid due date rejects entire edit");
    assertEqual("Finish report", tasks.getOwnedTask(t1.getId()).getTitle().getValue(),
        "US9 atomic rollback keeps old title");
    tasks.editTask(t1.getId(), "Updated report", Priority.MEDIUM, null);
    assertEqual("Updated report", tasks.getOwnedTask(t1.getId()).getTitle().getValue(),
        "US9 valid edit updates title");
    assertTrue(tasks.getOwnedTask(t1.getId()).getDueDate() == null, "US9 remove due date allowed");

    // US10: Change status
    assertThrowsType(() -> tasks.changeTaskStatus(t1.getId(), TaskStatus.PENDING),
        BusinessRuleException.class, "US10 same status rejected");
    tasks.changeTaskStatus(t1.getId(), TaskStatus.COMPLETED);
    assertEqual(1, lists.getMyLists().get(0).remainingTaskCount(), "US10 updates US5 count");
    assertThrowsType(() -> tasks.editTask(t1.getId(), "No edit", Priority.LOW, null),
        BusinessRuleException.class, "US9 completed task edit rejected");

    // US6: Delete list
    TaskList onlyCompleted = lists.createList("Archive");
    Task doneTask = tasks.addTask(onlyCompleted.getId(), "Done", Priority.LOW, null);
    tasks.changeTaskStatus(doneTask.getId(), TaskStatus.COMPLETED);
    assertThrowsType(() -> lists.deleteList(onlyCompleted.getId()),
        BusinessRuleException.class, "US6 completed task blocks list deletion");
    lists.deleteList(home.getId());
    assertEqual(2, lists.getMyLists().size(), "US6 empty list deleted");

    // US11: Delete task with confirmation
    assertTrue(!tasks.deleteTask(doneTask.getId(), false), "US11 cancel keeps task");
    assertTrue(tasks.deleteTask(doneTask.getId(), true), "US11 confirm deletes completed task");
    lists.deleteList(onlyCompleted.getId());
    assertEqual(1, lists.getMyLists().size(), "US6 deletable after last task removed");

    // Shared cross-user isolation (US4-US12)
    auth.logout();
    auth.login("sara", "securePass1");
    TaskList saraList = lists.createList("Work");
    assertEqual("Work", saraList.getName().getValue(), "US4 same list name allowed per user");
    assertThrowsWithMessage(() -> lists.deleteList(work.getId()), NotFoundException.MESSAGE,
        "Shared US6 cross-user message");
    assertThrowsWithMessage(() -> tasks.addTask(work.getId(), "X", Priority.LOW, null),
        NotFoundException.MESSAGE, "Shared US7 cross-user message");
    assertThrowsWithMessage(() -> tasks.getTasksInList(work.getId()),
        NotFoundException.MESSAGE, "Shared US8 cross-user message");
    assertThrowsWithMessage(() -> tasks.editTask(t2.getId(), "X", Priority.LOW, null),
        NotFoundException.MESSAGE, "Shared US9 cross-user message");
    assertThrowsWithMessage(() -> tasks.changeTaskStatus(t2.getId(), TaskStatus.COMPLETED),
        NotFoundException.MESSAGE, "Shared US10 cross-user message");
    assertThrowsWithMessage(() -> tasks.deleteTask(t2.getId(), true),
        NotFoundException.MESSAGE, "Shared US11 cross-user message");
    assertThrowsWithMessage(() -> tasks.getTasksInList(9999),
        NotFoundException.MESSAGE, "Shared missing ID message");

    // US12: Overdue ordering with later clock
    Task o1 = tasks.addTask(saraList.getId(), "Due Jun 10 B", Priority.HIGH, "2026-06-10");
    Task o2 = tasks.addTask(saraList.getId(), "Due Jun 05", Priority.MEDIUM, "2026-06-05");
    Task o3 = tasks.addTask(saraList.getId(), "Due Jun 10 A", Priority.LOW, "2026-06-10");
    Task oDone = tasks.addTask(saraList.getId(), "Completed Jun 02", Priority.LOW, "2026-06-02");
    tasks.changeTaskStatus(oDone.getId(), TaskStatus.COMPLETED);
    Task oToday = tasks.addTask(saraList.getId(), "Due Today Jun 12", Priority.LOW, "2026-06-12");

    Clock laterClock = Clock.fixed(Instant.parse("2026-06-12T00:00:00Z"), ZoneOffset.UTC);
    TaskService tasksLater = new TaskService(
        listRepo, taskRepo, new DueDateThenIdSortStrategy(), session, laterClock);

    List<OverdueTaskView> overdue = tasksLater.getOverdueTasks();
    assertEqual(3, overdue.size(), "US12 excludes completed and due-today tasks");
    assertEqual(o2.getId(), overdue.get(0).taskId(), "US12 oldest due date first");
    assertEqual(o1.getId(), overdue.get(1).taskId(), "US12 tie-break ascending ID (1)");
    assertEqual(o3.getId(), overdue.get(2).taskId(), "US12 tie-break ascending ID (2)");
    assertEqual("Work", overdue.get(0).listName(), "US12 includes list name");
    assertTrue(oToday.getId() != overdue.get(0).taskId(), "US12 excludes due today");
  }

  private static void verifyRepositoryContractsEmptyVsError() {
    UserRepository userRepo = new InMemoryUserRepository();
    TaskListRepository listRepo = new InMemoryTaskListRepository();
    TaskRepository taskRepo = new InMemoryTaskRepository();

    assertTrue(userRepo.findById(999).isEmpty(), "Repo contract: missing user returns Optional.empty");
    assertTrue(userRepo.findByUsername(new Username("ghost")).isEmpty(),
        "Repo contract: unknown username returns Optional.empty");
    assertTrue(listRepo.findAllByOwnerId(999).isEmpty(),
        "Repo contract: no lists returns empty List");
    assertTrue(taskRepo.findAllByListIds(Set.of()).isEmpty(),
        "Repo contract: empty listIds returns empty List");
    assertTrue(!listRepo.deleteById(999), "Repo contract: deleting missing list returns false");

    // Verify failing storage raises DataAccessException distinctly from empty result
    TaskRepository failingTaskRepo = new TaskRepository() {
      @Override
      public long nextId() {
        throw new DataAccessException("storage down");
      }

      @Override
      public Task save(Task task) {
        throw new DataAccessException("storage down");
      }

      @Override
      public Optional<Task> findById(long id) {
        throw new DataAccessException("storage down");
      }

      @Override
      public List<Task> findAllByListId(long listId) {
        throw new DataAccessException("storage down");
      }

      @Override
      public List<Task> findAllByListIds(Set<Long> listIds) {
        throw new DataAccessException("storage down");
      }

      @Override
      public int countByListId(long listId) {
        throw new DataAccessException("storage down");
      }

      @Override
      public int countIncompleteByListId(long listId) {
        throw new DataAccessException("storage down");
      }

      @Override
      public boolean deleteById(long id) {
        throw new DataAccessException("storage down");
      }
    };

    assertThrowsType(() -> failingTaskRepo.findById(1),
        DataAccessException.class, "Repo contract: storage error throws DataAccessException");
    assertTrue(listRepo.findById(1).isEmpty(),
        "Repo contract: empty result stays distinct from DataAccessException");
    assertTrue(!listRepo.existsByOwnerIdAndName(1, new ListName("Missing")),
        "Repo contract: exists returns false when absent");

    // Verify failing save() does NOT mutate the previously stored task reference in memory
    TaskRepository realRepo = new InMemoryTaskRepository();
    TaskListRepository realListRepo = new InMemoryTaskListRepository();
    UserRepository realUserRepo = new InMemoryUserRepository();
    SessionContext sess = new SessionContext();
    Clock fixed = Clock.fixed(Instant.parse("2026-06-01T00:00:00Z"), ZoneOffset.UTC);
    AuthService a = new AuthService(realUserRepo, new Sha256PasswordHasher(), sess, fixed);
    TaskListService ls = new TaskListService(realListRepo, realRepo, sess, fixed);
    a.register("bob", "validPass9");
    a.login("bob", "validPass9");
    TaskList list = ls.createList("Ops");
    boolean[] shouldFail = {false};
    TaskRepository flaky = new TaskRepository() {
      @Override
      public long nextId() {
        return realRepo.nextId();
      }

      @Override
      public Task save(Task task) {
        if (shouldFail[0]) {
          throw new DataAccessException("write failed");
        }
        return realRepo.save(task);
      }

      @Override
      public Optional<Task> findById(long id) {
        return realRepo.findById(id);
      }

      @Override
      public List<Task> findAllByListId(long listId) {
        return realRepo.findAllByListId(listId);
      }

      @Override
      public List<Task> findAllByListIds(Set<Long> listIds) {
        return realRepo.findAllByListIds(listIds);
      }

      @Override
      public int countByListId(long listId) {
        return realRepo.countByListId(listId);
      }

      @Override
      public int countIncompleteByListId(long listId) {
        return realRepo.countIncompleteByListId(listId);
      }

      @Override
      public boolean deleteById(long id) {
        return realRepo.deleteById(id);
      }
    };
    TaskService ts = new TaskService(
        realListRepo, flaky, new DueDateThenIdSortStrategy(), sess, fixed);
    Task saved = ts.addTask(list.getId(), "Original", Priority.LOW, "2026-06-10");
    shouldFail[0] = true;
    assertThrowsType(() -> ts.editTask(saved.getId(), "Corrupted", Priority.HIGH, null),
        DataAccessException.class, "Repo contract: save failure on edit throws DataAccessException");
    assertEqual("Original", realRepo.findById(saved.getId()).orElseThrow().getTitle().getValue(),
        "Repo contract: failed edit save keeps original title untouched");
    assertThrowsType(() -> ts.changeTaskStatus(saved.getId(), TaskStatus.COMPLETED),
        DataAccessException.class,
        "Repo contract: save failure on status throws DataAccessException");
    assertEqual(TaskStatus.PENDING, realRepo.findById(saved.getId()).orElseThrow().getStatus(),
        "Repo contract: failed status save keeps original status untouched");
  }

  private static void verifyEdgeCasesAndCliHelpers() {
    LocalDate today = LocalDate.of(2026, 6, 1);
    Clock fixedStart = Clock.fixed(today.atStartOfDay().toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
    UserRepository userRepo = new InMemoryUserRepository();
    TaskListRepository listRepo = new InMemoryTaskListRepository();
    TaskRepository taskRepo = new InMemoryTaskRepository();
    SessionContext session = new SessionContext();
    AuthService auth = new AuthService(userRepo, new Sha256PasswordHasher(), session, fixedStart);
    TaskListService lists = new TaskListService(listRepo, taskRepo, session, fixedStart);
    TaskService tasks = new TaskService(
        listRepo, taskRepo, new DueDateThenIdSortStrategy(), session, fixedStart);

    // Password of 8 spaces rejected, Unicode NBSP stripped
    assertThrowsType(() -> auth.register("blankPwdUser", "        "),
        ValidationException.class, "US1 whitespace-only 8-char password rejected");
    assertEqual("Alpha", new ListName("\u2003Alpha\u2003").getValue(),
        "US4 Unicode whitespace stripped from list name");
    assertEqual("Beta", new TaskTitle("\u2003Beta\u2003").getValue(),
        "US7 Unicode whitespace stripped from task title");

    // US7 boundaries: dueDate == today, leap years, blank title, null priority
    auth.register("userA", "passwordA1");
    auth.register("userB", "passwordB1");
    auth.login("userA", "passwordA1");
    TaskList listA1 = lists.createList("Study");
    TaskList listA2 = lists.createList("Errands");
    Task dueToday = tasks.addTask(listA1.getId(), "Due today", Priority.MEDIUM, "2026-06-01");
    assertEqual(LocalDate.of(2026, 6, 1), dueToday.getDueDate().getValue(),
        "US7 due date equal to today allowed");
    assertThrowsType(() -> tasks.addTask(listA1.getId(), "   ", Priority.LOW, null),
        ValidationException.class, "US7 blank title rejected");
    assertThrowsType(() -> tasks.addTask(listA1.getId(), "NoPrio", null, null),
        ValidationException.class, "US7 null priority rejected");
    assertThrowsType(() -> tasks.addTask(listA1.getId(), "BadLeap", Priority.LOW, "2027-02-29"),
        ValidationException.class, "US7 non-leap Feb 29 rejected");
    Task validLeap = tasks.addTask(listA1.getId(), "Leap2028", Priority.LOW, "2028-02-29");
    assertEqual(LocalDate.of(2028, 2, 29), validLeap.getDueDate().getValue(),
        "US7 valid leap Feb 29 accepted");

    // US12 across multiple lists & user isolation
    Task aOld = tasks.addTask(listA2.getId(), "Old Errand", Priority.HIGH, "2026-06-02");
    Task aMid = tasks.addTask(listA1.getId(), "Mid Study", Priority.LOW, "2026-06-03");
    auth.logout();
    auth.login("userB", "passwordB1");
    TaskList listB = lists.createList("Other");
    tasks.addTask(listB.getId(), "Other User Overdue", Priority.HIGH, "2026-06-01");
    auth.logout();
    auth.login("userA", "passwordA1");
    Clock later = Clock.fixed(Instant.parse("2026-06-05T00:00:00Z"), ZoneOffset.UTC);
    TaskService tasksLater = new TaskService(
        listRepo, taskRepo, new DueDateThenIdSortStrategy(), session, later);
    List<OverdueTaskView> overdue = tasksLater.getOverdueTasks();
    assertEqual(3, overdue.size(), "US12 aggregates across multiple lists and isolates users");
    assertEqual(dueToday.getId(), overdue.get(0).taskId(), "US12 listA1 Jun 01 first");
    assertEqual(aOld.getId(), overdue.get(1).taskId(), "US12 listA2 Jun 02 second");
    assertEqual("Errands", overdue.get(1).listName(), "US12 carries owning list name from listA2");
    assertEqual(aMid.getId(), overdue.get(2).taskId(), "US12 listA1 Jun 03 third");

    // CLI parsing & TaskViewRenderer empty/no-due-date messages
    assertEqual(Priority.LOW, Priority.parse("1"), "CLI Priority.parse numeric code 1");
    assertEqual(Priority.HIGH, Priority.parse("High"), "CLI Priority.parse label");
    assertEqual(TaskStatus.COMPLETED, TaskStatus.parse("2"), "CLI TaskStatus.parse numeric code 2");
    assertEqual(TaskStatus.PENDING, TaskStatus.parse("todo"),
        "CLI TaskStatus.parse alias todo");
    List<String> lines = new ArrayList<>();
    TaskViewRenderer renderer = new TaskViewRenderer(lines::add);
    renderer.renderListSummaries(List.of());
    renderer.renderTasks(List.of());
    renderer.renderOverdueTasks(List.of());
    renderer.renderTasks(List.of(new Task(
        1, 1, new TaskTitle("Plain"), Priority.LOW, null, LocalDate.of(2026, 6, 1).atStartOfDay())));
    assertEqual("You have not created any lists yet.", lines.get(0), "CLI US5 empty lists message");
    assertEqual("This list is empty.", lines.get(1), "CLI US8 empty list message");
    assertEqual("You have no overdue tasks.", lines.get(2), "CLI US12 empty overdue message");
    assertTrue(lines.get(4).contains("No due date"), "CLI US8 prints exact no-due-date label");

    ConsoleIo io = new ConsoleIo(new Scanner(
        new ByteArrayInputStream("42\nnotnum\n".getBytes(StandardCharsets.UTF_8))));
    assertEqual(42L, io.readLong(""), "CLI ConsoleIo parses numeric ID");
    assertThrowsType(() -> io.readLong(""), IllegalArgumentException.class,
        "CLI ConsoleIo rejects non-numeric ID");
  }

  private static void assertTrue(boolean condition, String name) {
    if (!condition) {
      throw new AssertionError("FAILED: " + name);
    }
    passed++;
  }

  private static void assertEqual(Object expected, Object actual, String name) {
    if (!java.util.Objects.equals(expected, actual)) {
      throw new AssertionError("FAILED: " + name + " | expected=" + expected + " actual=" + actual);
    }
    passed++;
  }

  private static void assertThrowsType(
      Runnable action, Class<? extends Throwable> expectedType, String name) {
    try {
      action.run();
    } catch (Throwable ex) {
      if (expectedType.isInstance(ex)) {
        passed++;
        return;
      }
      throw new AssertionError("FAILED: " + name + " | expected " + expectedType.getSimpleName()
          + " but got " + ex.getClass().getSimpleName() + ": " + ex.getMessage());
    }
    throw new AssertionError("FAILED (no exception): " + name);
  }

  private static void assertThrowsWithMessage(Runnable action, String message, String name) {
    try {
      action.run();
    } catch (RuntimeException ex) {
      assertEqual(message, ex.getMessage(), name);
      return;
    }
    throw new AssertionError("FAILED (no exception): " + name);
  }
}
