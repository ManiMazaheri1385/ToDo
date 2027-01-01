package ir.todo;

import ir.todo.model.*;
import ir.todo.service.TodoService;
import java.lang.reflect.Field;
import java.time.*;
import java.util.List;

/**
 * Automated behavioral verification suite covering all 12 user stories for v1-initial.
 */
public final class BehaviorVerificationTest {
  private static int passed = 0;

  private BehaviorVerificationTest() {
  }

  public static void main(String[] args) throws Exception {
    LocalDate today = LocalDate.of(2026, 6, 1);
    Clock fixedClock = Clock.fixed(today.atStartOfDay().toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
    TodoService service = new TodoService(fixedClock);

    // US1: Register
    User ali = service.register("  ali  ", "password123");
    assertEqual("ali", ali.getUsername().getValue(), "US1 trim username");
    assertTrue(!ali.getPasswordHash().getValue().equals("password123"), "US1 password stored hashed");
    assertThrows(() -> service.register("   ", "password123"), "US1 blank username rejected");
    assertThrows(() -> service.register("ali", "password123"), "US1 duplicate username rejected");
    assertThrows(() -> service.register("sara", "short"), "US1 short password rejected");
    User sara = service.register("sara", "securePass1");

    // US2: Login
    assertThrows(() -> service.login("ali", "wrongpass"), "US2 wrong password rejected");
    assertTrue(!service.isLoggedIn(), "US2 failed login stays guest");
    service.login("  ali  ", "password123");
    assertTrue(service.isLoggedIn(), "US2 valid login succeeds");

    // US3: Logout blocks US4-US12
    service.logout();
    assertTrue(!service.isLoggedIn(), "US3 logout clears session");
    assertThrows(() -> service.createList("Work"), "US3 US4 blocked after logout");
    assertThrows(service::getMyLists, "US3 US5 blocked after logout");
    assertThrows(() -> service.deleteList(1), "US3 US6 blocked after logout");
    assertThrows(() -> service.addTask(1, "T", Priority.HIGH, null), "US3 US7 blocked after logout");
    assertThrows(() -> service.getTasksInList(1), "US3 US8 blocked after logout");
    assertThrows(() -> service.editTask(1, "T", Priority.LOW, null), "US3 US9 blocked after logout");
    assertThrows(() -> service.changeTaskStatus(1, TaskStatus.COMPLETED), "US3 US10 blocked after logout");
    assertThrows(() -> service.deleteTask(1, true), "US3 US11 blocked after logout");
    assertThrows(service::getOverdueTasks, "US3 US12 blocked after logout");

    // US4 & US5: Lists
    service.login("ali", "password123");
    assertTrue(service.getMyLists().isEmpty(), "US5 empty list collection when user has no lists");
    TaskList work = service.createList("  Work  ");
    TaskList home = service.createList("Home");
    assertEqual("Work", work.getName().getValue(), "US4 list name trimmed");
    assertThrows(() -> service.createList("Work"), "US4 duplicate list name per user rejected");
    assertThrows(() -> service.createList(" "), "US4 blank list name rejected");
    assertThrows(() -> service.createList("x".repeat(41)), "US4 over 40 chars list name rejected");

    // US7: Add Task
    Task t1 = service.addTask(work.getId(), "  Finish report  ", Priority.HIGH, "2026-06-05");
    Task t2 = service.addTask(work.getId(), "Finish report", Priority.LOW, "");
    assertEqual("Finish report", t1.getTitle().getValue(), "US7 trim title");
    assertEqual(TaskStatus.PENDING, t1.getStatus(), "US7 initial status PENDING");
    assertEqual("No due date", DueDate.formatDisplay(t2.getDueDate()), "US8 no due date label");
    assertEqual(2, service.getMyLists().get(0).remainingTaskCount(), "US5 counts incomplete tasks");
    assertEqual(0, service.getMyLists().get(1).remainingTaskCount(), "US5 empty list has 0 count");
    assertThrows(() -> service.addTask(work.getId(), "x".repeat(81), Priority.LOW, null),
        "US7 title > 80 rejected");
    assertThrows(() -> service.addTask(work.getId(), "Bad date", Priority.LOW, "2026-05-31"),
        "US7 past due date rejected");
    assertThrows(() -> service.addTask(work.getId(), "Invalid", Priority.LOW, "not-a-date"),
        "US7 invalid date format rejected");

    // US8: View tasks in list
    List<Task> workTasks = service.getTasksInList(work.getId());
    assertEqual(2, workTasks.size(), "US8 returns all tasks in list");
    assertTrue(service.getTasksInList(home.getId()).isEmpty(), "US8 empty list returns empty");

    // US9: Edit task (atomic)
    assertThrows(() -> service.editTask(t1.getId(), "Valid new title", Priority.MEDIUM, "2020-01-01"),
        "US9 invalid due date rejects entire edit");
    assertEqual("Finish report", service.getOwnedTask(t1.getId()).getTitle().getValue(),
        "US9 atomic rollback keeps old title");
    service.editTask(t1.getId(), "Updated report", Priority.MEDIUM, null);
    assertEqual("Updated report", service.getOwnedTask(t1.getId()).getTitle().getValue(),
        "US9 valid edit updates title");
    assertTrue(service.getOwnedTask(t1.getId()).getDueDate() == null,
        "US9 removing due date allowed");

    // US10: Change status
    assertThrows(() -> service.changeTaskStatus(t1.getId(), TaskStatus.PENDING),
        "US10 setting same status rejected");
    service.changeTaskStatus(t1.getId(), TaskStatus.COMPLETED);
    assertEqual(1, service.getMyLists().get(0).remainingTaskCount(),
        "US10 completing task updates US5 count");
    assertThrows(() -> service.editTask(t1.getId(), "No edit", Priority.LOW, null),
        "US9 editing completed task rejected");

    // US6: Delete list
    TaskList emptyOnlyCompleted = service.createList("Archive");
    Task doneTask = service.addTask(emptyOnlyCompleted.getId(), "Done", Priority.LOW, null);
    service.changeTaskStatus(doneTask.getId(), TaskStatus.COMPLETED);
    assertThrows(() -> service.deleteList(emptyOnlyCompleted.getId()),
        "US6 completed task prevents list deletion");
    service.deleteList(home.getId());
    assertEqual(2, service.getMyLists().size(), "US6 empty list deleted");

    // US11: Delete task with confirmation
    assertTrue(!service.deleteTask(doneTask.getId(), false), "US11 cancel keeps task");
    assertTrue(service.deleteTask(doneTask.getId(), true), "US11 confirmed deletes completed task");
    service.deleteList(emptyOnlyCompleted.getId());
    assertEqual(1, service.getMyLists().size(), "US6 list deletable after removing last task");

    // Cross-user isolation (shared constraint US4-US12)
    service.logout();
    service.login("sara", "securePass1");
    TaskList saraList = service.createList("Work"); // allowed: different user
    assertEqual("Work", saraList.getName().getValue(), "US4 same list name allowed for other user");
    assertThrowsWithMessage(() -> service.deleteList(work.getId()), "Item not found",
        "Shared US6 cross-user returns exact not-found message");
    assertThrowsWithMessage(() -> service.addTask(work.getId(), "X", Priority.LOW, null),
        "Item not found", "Shared US7 cross-user returns exact not-found message");
    assertThrowsWithMessage(() -> service.getTasksInList(work.getId()), "Item not found",
        "Shared US8 cross-user returns exact not-found message");
    assertThrowsWithMessage(() -> service.editTask(t2.getId(), "X", Priority.LOW, null),
        "Item not found", "Shared US9 cross-user returns exact not-found message");
    assertThrowsWithMessage(() -> service.changeTaskStatus(t2.getId(), TaskStatus.COMPLETED),
        "Item not found", "Shared US10 cross-user returns exact not-found message");
    assertThrowsWithMessage(() -> service.deleteTask(t2.getId(), true), "Item not found",
        "Shared US11 cross-user returns exact not-found message");
    assertThrowsWithMessage(() -> service.getTasksInList(9999), "Item not found",
        "Shared missing ID returns exact not-found message");

    // US12: Overdue tasks (simulate clock advancing past due dates)
    Task o1 = service.addTask(saraList.getId(), "Due Jun 10 B", Priority.HIGH, "2026-06-10");
    Task o2 = service.addTask(saraList.getId(), "Due Jun 05", Priority.MEDIUM, "2026-06-05");
    Task o3 = service.addTask(saraList.getId(), "Due Jun 10 A", Priority.LOW, "2026-06-10");
    Task oDone = service.addTask(saraList.getId(), "Completed Jun 02", Priority.LOW, "2026-06-02");
    service.changeTaskStatus(oDone.getId(), TaskStatus.COMPLETED);
    Task oToday = service.addTask(saraList.getId(), "Due Today Jun 12", Priority.LOW, "2026-06-12");

    // Move clock inside service to 2026-06-12
    Field clockField = TodoService.class.getDeclaredField("clock");
    clockField.setAccessible(true);
    clockField.set(service, Clock.fixed(Instant.parse("2026-06-12T00:00:00Z"), ZoneOffset.UTC));

    List<OverdueTaskView> overdue = service.getOverdueTasks();
    assertEqual(3, overdue.size(), "US12 excludes completed and due-today tasks");
    assertEqual(o2.getId(), overdue.get(0).taskId(), "US12 oldest due date first");
    assertEqual(o1.getId(), overdue.get(1).taskId(), "US12 tie-break ascending ID (first)");
    assertEqual(o3.getId(), overdue.get(2).taskId(), "US12 tie-break ascending ID (second)");
    assertEqual("Work", overdue.get(0).listName(), "US12 includes owning list name");
    assertTrue(oToday.getId() != overdue.get(0).taskId(), "US12 due today excluded");

    System.out.println("V1 VERIFICATION PASSED: " + passed + " assertions OK.");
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

  private static void assertThrows(Runnable action, String name) {
    try {
      action.run();
    } catch (RuntimeException expected) {
      passed++;
      return;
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
