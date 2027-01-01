package ir.todo.model;

import java.time.LocalDateTime;

/**
 * Entity representing a personal task list owned by a user.
 */
public class TaskList {
  private final long id;
  private final long ownerId;
  private final ListName name;
  private final LocalDateTime createdAt;

  /**
   * Creates a new task list entity.
   *
   * @param id the unique list identifier.
   * @param ownerId the owning user identifier.
   * @param name the validated list name.
   * @param createdAt the creation timestamp.
   */
  public TaskList(long id, long ownerId, ListName name, LocalDateTime createdAt) {
    if (name == null || createdAt == null) {
      throw new IllegalArgumentException("Task list details are incomplete.");
    }
    this.id = id;
    this.ownerId = ownerId;
    this.name = name;
    this.createdAt = createdAt;
  }

  public long getId() {
    return id;
  }

  public long getOwnerId() {
    return ownerId;
  }

  public ListName getName() {
    return name;
  }

  public LocalDateTime getCreatedAt() {
    return createdAt;
  }

  /**
   * Checks whether this list belongs to the specified user.
   *
   * @param userId the user identifier to check.
   * @return true if owned by the given user, false otherwise.
   */
  public boolean isOwnedBy(long userId) {
    return this.ownerId == userId;
  }
}
