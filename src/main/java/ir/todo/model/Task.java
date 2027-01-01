package ir.todo.model;

import java.time.*;

/**
 * Entity representing a task belonging to a task list.
 */
public class Task {
  private final long id;
  private final long listId;
  private TaskTitle title;
  private Priority priority;
  private DueDate dueDate;
  private TaskStatus status;
  private final LocalDateTime createdAt;

  /**
   * Creates a new task entity with initial status {@link TaskStatus#PENDING}.
   *
   * @param id the unique task identifier.
   * @param listId the parent task list identifier.
   * @param title the validated task title.
   * @param priority the task priority.
   * @param dueDate the optional due date, or null if absent.
   * @param createdAt the creation timestamp.
   */
  public Task(
      long id,
      long listId,
      TaskTitle title,
      Priority priority,
      DueDate dueDate,
      LocalDateTime createdAt) {
    if (title == null || priority == null || createdAt == null) {
      throw new IllegalArgumentException("Task details are incomplete.");
    }
    this.id = id;
    this.listId = listId;
    this.title = title;
    this.priority = priority;
    this.dueDate = dueDate;
    this.status = TaskStatus.PENDING;
    this.createdAt = createdAt;
  }

  /**
   * Creates an independent copy of an existing task so mutations stay isolated until saved.
   *
   * @param other the task to copy.
   */
  public Task(Task other) {
    if (other == null) {
      throw new IllegalArgumentException("Task details are incomplete.");
    }
    this.id = other.id;
    this.listId = other.listId;
    this.title = other.title;
    this.priority = other.priority;
    this.dueDate = other.dueDate;
    this.status = other.status;
    this.createdAt = other.createdAt;
  }

  public long getId() {
    return id;
  }

  public long getListId() {
    return listId;
  }

  public TaskTitle getTitle() {
    return title;
  }

  public Priority getPriority() {
    return priority;
  }

  public DueDate getDueDate() {
    return dueDate;
  }

  public TaskStatus getStatus() {
    return status;
  }

  public LocalDateTime getCreatedAt() {
    return createdAt;
  }

  /**
   * Atomically updates title, priority, and optional due date for a pending task.
   *
   * @param newTitle the validated replacement title.
   * @param newPriority the replacement priority.
   * @param newDueDate the replacement due date, or null to remove it.
   * @throws IllegalStateException if the task is already completed.
   */
  public void edit(TaskTitle newTitle, Priority newPriority, DueDate newDueDate) {
    if (status != TaskStatus.PENDING) {
      throw new IllegalStateException("Only pending tasks can be edited.");
    }
    if (newTitle == null || newPriority == null) {
      throw new IllegalArgumentException("Title and priority are required.");
    }
    this.title = newTitle;
    this.priority = newPriority;
    this.dueDate = newDueDate;
  }

  /**
   * Changes the completion status of this task.
   *
   * @param newStatus the target status, which must differ from the current status.
   * @throws IllegalArgumentException if newStatus is null.
   * @throws IllegalStateException if newStatus equals the current status.
   */
  public void changeStatus(TaskStatus newStatus) {
    if (newStatus == null) {
      throw new IllegalArgumentException("New status is required.");
    }
    if (this.status == newStatus) {
      throw new IllegalStateException(
          "Task is already in status \"" + status.getDisplayLabel() + "\".");
    }
    this.status = newStatus;
  }

  /**
   * Checks whether this task is incomplete and strictly past its due date.
   *
   * @param today the reference current date.
   * @return true if overdue, false otherwise.
   */
  public boolean isOverdue(LocalDate today) {
    return status == TaskStatus.PENDING && dueDate != null && dueDate.isBefore(today);
  }
}
