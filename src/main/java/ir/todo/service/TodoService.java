package ir.todo.service;

import ir.todo.model.*;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.time.*;
import java.util.*;

/**
 * Initial monolithic application service containing business rules and in-memory storage.
 */
public class TodoService {
  public static final String NOT_FOUND_MESSAGE = "Item not found";
  public static final int MIN_PASSWORD_LENGTH = 8;

  private final Map<Long, User> users = new HashMap<>();
  private final Map<Long, TaskList> taskLists = new HashMap<>();
  private final Map<Long, Task> tasks = new HashMap<>();
  private final SecureRandom secureRandom = new SecureRandom();
  private final Clock clock;

  private long nextUserId = 1;
  private long nextListId = 1;
  private long nextTaskId = 1;
  private Long currentUserId;

  /**
   * Creates the initial service using the system default clock.
   */
  public TodoService() {
    this(Clock.systemDefaultZone());
  }

  /**
   * Creates the initial service with a configurable clock for deterministic tests.
   *
   * @param clock the clock used to evaluate dates and timestamps.
   */
  public TodoService(Clock clock) {
    this.clock = clock;
  }

  /**
   * Registers a new user account (User Story 1).
   *
   * @param rawUsername the requested username.
   * @param rawPassword the requested password (at least 8 characters).
   * @return the newly registered user.
   */
  public User register(String rawUsername, String rawPassword) {
    Username username = new Username(rawUsername);
    if (rawPassword == null || rawPassword.length() < MIN_PASSWORD_LENGTH) {
      throw new IllegalArgumentException("Password must be at least 8 characters long.");
    }
    for (User existing : users.values()) {
      if (existing.getUsername().equals(username)) {
        throw new IllegalArgumentException("This username is already registered.");
      }
    }
    PasswordHash hash = new PasswordHash(hashPassword(rawPassword));
    User user = new User(nextUserId++, username, hash, LocalDateTime.now(clock));
    users.put(user.getId(), user);
    return user;
  }

  /**
   * Authenticates a user and opens an active session (User Story 2).
   *
   * @param rawUsername the username to authenticate.
   * @param rawPassword the password to verify.
   * @return the authenticated user.
   */
  public User login(String rawUsername, String rawPassword) {
    if (rawUsername == null || rawUsername.trim().isEmpty()
        || rawPassword == null || rawPassword.isEmpty()) {
      throw new IllegalStateException("Invalid username or password.");
    }
    String trimmed = rawUsername.trim();
    for (User user : users.values()) {
      if (user.getUsername().getValue().equals(trimmed)
          && verifyPassword(rawPassword, user.getPasswordHash().getValue())) {
        this.currentUserId = user.getId();
        return user;
      }
    }
    throw new IllegalStateException("Invalid username or password.");
  }

  /**
   * Terminates the current user session (User Story 3).
   */
  public void logout() {
    this.currentUserId = null;
  }

  /**
   * Returns true if a user is currently authenticated.
   *
   * @return true when logged in, false when guest.
   */
  public boolean isLoggedIn() {
    return currentUserId != null;
  }

  /**
   * Returns the currently authenticated username.
   *
   * @return the active user's username.
   */
  public String getCurrentUsername() {
    long uid = requireAuthenticatedUser();
    return users.get(uid).getUsername().getValue();
  }

  /**
   * Creates a new task list for the current user (User Story 4).
   *
   * @param rawName the requested list name.
   * @return the created task list.
   */
  public TaskList createList(String rawName) {
    long uid = requireAuthenticatedUser();
    ListName name = new ListName(rawName);
    for (TaskList list : taskLists.values()) {
      if (list.isOwnedBy(uid) && list.getName().equals(name)) {
        throw new IllegalArgumentException("You already have a list with this name.");
      }
    }
    TaskList list = new TaskList(nextListId++, uid, name, LocalDateTime.now(clock));
    taskLists.put(list.getId(), list);
    return list;
  }

  /**
   * Lists all task lists of the current user with remaining incomplete task counts (User Story 5).
   *
   * @return list summaries ordered by list identifier.
   */
  public List<TaskListSummary> getMyLists() {
    long uid = requireAuthenticatedUser();
    List<TaskListSummary> summaries = new ArrayList<>();
    for (TaskList list : taskLists.values()) {
      if (!list.isOwnedBy(uid)) {
        continue;
      }
      int remaining = 0;
      for (Task task : tasks.values()) {
        if (task.getListId() == list.getId() && task.getStatus() == TaskStatus.PENDING) {
          remaining++;
        }
      }
      summaries.add(new TaskListSummary(list.getId(), list.getName().getValue(), remaining));
    }
    summaries.sort(Comparator.comparingLong(TaskListSummary::id));
    return summaries;
  }

  /**
   * Deletes an empty task list owned by the current user (User Story 6).
   *
   * @param listId the identifier of the list to delete.
   */
  public void deleteList(long listId) {
    long uid = requireAuthenticatedUser();
    TaskList list = findOwnedListOrThrow(listId, uid);
    for (Task task : tasks.values()) {
      if (task.getListId() == list.getId()) {
        throw new IllegalStateException(
            "Non-empty list cannot be deleted; even a completed task prevents deletion.");
      }
    }
    taskLists.remove(list.getId());
  }

  /**
   * Adds a new task to a list owned by the current user (User Story 7).
   *
   * @param listId the parent list identifier.
   * @param rawTitle the task title (1 to 80 chars after trim).
   * @param priority the task priority.
   * @param rawDueDate optional ISO Gregorian due date (YYYY-MM-DD), or blank/null.
   * @return the newly created task.
   */
  public Task addTask(long listId, String rawTitle, Priority priority, String rawDueDate) {
    long uid = requireAuthenticatedUser();
    TaskList list = findOwnedListOrThrow(listId, uid);
    TaskTitle title = new TaskTitle(rawTitle);
    if (priority == null) {
      throw new IllegalArgumentException("Task priority is required.");
    }
    DueDate dueDate = DueDate.parseOptionalFutureOrToday(rawDueDate, LocalDate.now(clock));
    Task task = new Task(
        nextTaskId++, list.getId(), title, priority, dueDate, LocalDateTime.now(clock));
    tasks.put(task.getId(), task);
    return task;
  }

  /**
   * Retrieves all tasks belonging to a list owned by the current user (User Story 8).
   *
   * @param listId the list identifier.
   * @return tasks ordered by identifier ascending.
   */
  public List<Task> getTasksInList(long listId) {
    long uid = requireAuthenticatedUser();
    TaskList list = findOwnedListOrThrow(listId, uid);
    List<Task> result = new ArrayList<>();
    for (Task task : tasks.values()) {
      if (task.getListId() == list.getId()) {
        result.add(task);
      }
    }
    result.sort(Comparator.comparingLong(Task::getId));
    return result;
  }

  /**
   * Atomically edits a pending task's title, priority, and due date (User Story 9).
   *
   * @param taskId the identifier of the task to edit.
   * @param rawTitle the replacement title.
   * @param priority the replacement priority.
   * @param rawDueDate the replacement optional due date (blank/null removes due date).
   * @return the updated task.
   */
  public Task editTask(long taskId, String rawTitle, Priority priority, String rawDueDate) {
    long uid = requireAuthenticatedUser();
    Task task = findOwnedTaskOrThrow(taskId, uid);
    if (task.getStatus() != TaskStatus.PENDING) {
      throw new IllegalStateException("Only pending tasks can be edited.");
    }
    TaskTitle newTitle = new TaskTitle(rawTitle);
    if (priority == null) {
      throw new IllegalArgumentException("Task priority is required.");
    }
    DueDate newDueDate = DueDate.parseOptionalFutureOrToday(rawDueDate, LocalDate.now(clock));
    task.edit(newTitle, priority, newDueDate);
    return task;
  }

  /**
   * Changes the completion status of a task owned by the current user (User Story 10).
   *
   * @param taskId the task identifier.
   * @param newStatus the desired target status.
   * @return the updated task.
   */
  public Task changeTaskStatus(long taskId, TaskStatus newStatus) {
    long uid = requireAuthenticatedUser();
    Task task = findOwnedTaskOrThrow(taskId, uid);
    task.changeStatus(newStatus);
    return task;
  }

  /**
   * Finds a task owned by the current user for confirmation before deletion (User Story 11).
   *
   * @param taskId the task identifier.
   * @return the owned task.
   */
  public Task getOwnedTask(long taskId) {
    long uid = requireAuthenticatedUser();
    return findOwnedTaskOrThrow(taskId, uid);
  }

  /**
   * Deletes a task owned by the current user regardless of status (User Story 11).
   *
   * @param taskId the task identifier.
   * @param confirmed whether the user explicitly confirmed deletion.
   * @return true if deleted, false if cancelled.
   */
  public boolean deleteTask(long taskId, boolean confirmed) {
    long uid = requireAuthenticatedUser();
    Task task = findOwnedTaskOrThrow(taskId, uid);
    if (!confirmed) {
      return false;
    }
    tasks.remove(task.getId());
    return true;
  }

  /**
   * Retrieves all overdue incomplete tasks across all lists of the current user (User Story 12).
   *
   * @return overdue task views sorted by oldest due date then ascending task ID.
   */
  public List<OverdueTaskView> getOverdueTasks() {
    long uid = requireAuthenticatedUser();
    LocalDate today = LocalDate.now(clock);
    List<OverdueTaskView> overdue = new ArrayList<>();
    for (Task task : tasks.values()) {
      TaskList list = taskLists.get(task.getListId());
      if (list == null || !list.isOwnedBy(uid)) {
        continue;
      }
      if (task.isOverdue(today)) {
        overdue.add(new OverdueTaskView(
            task.getId(),
            list.getName().getValue(),
            task.getTitle().getValue(),
            task.getPriority(),
            task.getDueDate().getValue()));
      }
    }
    overdue.sort(Comparator.comparing(OverdueTaskView::dueDate)
        .thenComparingLong(OverdueTaskView::taskId));
    return overdue;
  }

  private long requireAuthenticatedUser() {
    if (currentUserId == null) {
      throw new IllegalStateException("Please login first to perform this operation.");
    }
    return currentUserId;
  }

  private TaskList findOwnedListOrThrow(long listId, long uid) {
    TaskList list = taskLists.get(listId);
    if (list == null || !list.isOwnedBy(uid)) {
      throw new IllegalArgumentException(NOT_FOUND_MESSAGE);
    }
    return list;
  }

  private Task findOwnedTaskOrThrow(long taskId, long uid) {
    Task task = tasks.get(taskId);
    if (task == null) {
      throw new IllegalArgumentException(NOT_FOUND_MESSAGE);
    }
    TaskList list = taskLists.get(task.getListId());
    if (list == null || !list.isOwnedBy(uid)) {
      throw new IllegalArgumentException(NOT_FOUND_MESSAGE);
    }
    return task;
  }

  private String hashPassword(String rawPassword) {
    byte[] salt = new byte[16];
    secureRandom.nextBytes(salt);
    String saltEncoded = Base64.getEncoder().encodeToString(salt);
    return saltEncoded + "$" + sha256(saltEncoded + ":" + rawPassword);
  }

  private boolean verifyPassword(String rawPassword, String storedHash) {
    int sep = storedHash.indexOf('$');
    if (sep <= 0) {
      return false;
    }
    String saltEncoded = storedHash.substring(0, sep);
    String expected = storedHash.substring(sep + 1);
    String actual = sha256(saltEncoded + ":" + rawPassword);
    return MessageDigest.isEqual(
        expected.getBytes(StandardCharsets.UTF_8),
        actual.getBytes(StandardCharsets.UTF_8));
  }

  private String sha256(String input) {
    try {
      MessageDigest digest = MessageDigest.getInstance("SHA-256");
      byte[] hashed = digest.digest(input.getBytes(StandardCharsets.UTF_8));
      return Base64.getEncoder().encodeToString(hashed);
    } catch (NoSuchAlgorithmException ex) {
      throw new IllegalStateException("Hash algorithm is not available.", ex);
    }
  }
}
