package ir.todo.service;

import ir.todo.model.*;
import ir.todo.model.exception.*;
import ir.todo.repository.*;
import ir.todo.service.port.TaskOperations;
import ir.todo.service.strategy.OverdueTaskSortStrategy;
import java.time.*;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Application service responsible for task management use cases (US7–US12).
 */
public class TaskService implements TaskOperations {
  private final TaskListRepository taskListRepository;
  private final TaskRepository taskRepository;
  private final OverdueTaskSortStrategy overdueSortStrategy;
  private final SessionContext sessionContext;
  private final Clock clock;

  /**
   * Creates a task service with constructor-injected repository and strategy contracts (DIP/OCP).
   *
   * @param taskListRepository repository contract for verifying list ownership.
   * @param taskRepository repository contract for task persistence.
   * @param overdueSortStrategy strategy determining overdue task display order.
   * @param sessionContext session state holder.
   * @param clock clock for due date validation and overdue checks.
   */
  public TaskService(
      TaskListRepository taskListRepository,
      TaskRepository taskRepository,
      OverdueTaskSortStrategy overdueSortStrategy,
      SessionContext sessionContext,
      Clock clock) {
    this.taskListRepository = Objects.requireNonNull(taskListRepository, "taskListRepository");
    this.taskRepository = Objects.requireNonNull(taskRepository, "taskRepository");
    this.overdueSortStrategy = Objects.requireNonNull(overdueSortStrategy, "overdueSortStrategy");
    this.sessionContext = Objects.requireNonNull(sessionContext, "sessionContext");
    this.clock = Objects.requireNonNull(clock, "clock");
  }

  @Override
  public Task addTask(long listId, String rawTitle, Priority priority, String rawDueDate) {
    User current = sessionContext.requireCurrentUser();
    TaskList list = findOwnedListOrThrow(listId, current.getId());
    TaskTitle title = validateTitle(rawTitle);
    validatePriority(priority);
    DueDate dueDate = validateOptionalDueDate(rawDueDate);

    Task task = new Task(
        taskRepository.nextId(), list.getId(), title, priority, dueDate, LocalDateTime.now(clock));
    return taskRepository.save(task);
  }

  @Override
  public List<Task> getTasksInList(long listId) {
    User current = sessionContext.requireCurrentUser();
    TaskList list = findOwnedListOrThrow(listId, current.getId());
    return taskRepository.findAllByListId(list.getId());
  }

  @Override
  public Task editTask(long taskId, String rawTitle, Priority priority, String rawDueDate) {
    User current = sessionContext.requireCurrentUser();
    Task task = findOwnedTaskOrThrow(taskId, current.getId());
    if (task.getStatus() != TaskStatus.PENDING) {
      throw new BusinessRuleException("Only pending tasks can be edited.");
    }
    // Validate all replacement fields before mutating the task so edits remain atomic.
    TaskTitle newTitle = validateTitle(rawTitle);
    validatePriority(priority);
    DueDate newDueDate = validateOptionalDueDate(rawDueDate);

    Task updated = new Task(task);
    updated.edit(newTitle, priority, newDueDate);
    return taskRepository.save(updated);
  }

  @Override
  public Task changeTaskStatus(long taskId, TaskStatus newStatus) {
    User current = sessionContext.requireCurrentUser();
    Task task = findOwnedTaskOrThrow(taskId, current.getId());
    Task updated = new Task(task);
    try {
      updated.changeStatus(newStatus);
    } catch (IllegalArgumentException ex) {
      throw new ValidationException(ex.getMessage());
    } catch (IllegalStateException ex) {
      throw new BusinessRuleException(ex.getMessage());
    }
    return taskRepository.save(updated);
  }

  @Override
  public Task getOwnedTask(long taskId) {
    User current = sessionContext.requireCurrentUser();
    return findOwnedTaskOrThrow(taskId, current.getId());
  }

  @Override
  public boolean deleteTask(long taskId, boolean confirmed) {
    User current = sessionContext.requireCurrentUser();
    Task task = findOwnedTaskOrThrow(taskId, current.getId());
    if (!confirmed) {
      return false;
    }
    return taskRepository.deleteById(task.getId());
  }

  @Override
  public List<OverdueTaskView> getOverdueTasks() {
    User current = sessionContext.requireCurrentUser();
    Map<Long, TaskList> ownedListsById = taskListRepository.findAllByOwnerId(current.getId())
        .stream()
        .collect(Collectors.toMap(TaskList::getId, Function.identity()));

    if (ownedListsById.isEmpty()) {
      return List.of();
    }

    LocalDate today = LocalDate.now(clock);
    return taskRepository.findAllByListIds(ownedListsById.keySet()).stream()
        .filter(task -> task.isOverdue(today))
        .map(task -> new OverdueTaskView(
            task.getId(),
            ownedListsById.get(task.getListId()).getName().getValue(),
            task.getTitle().getValue(),
            task.getPriority(),
            task.getDueDate().getValue()))
        .sorted(overdueSortStrategy.comparator())
        .toList();
  }

  private TaskList findOwnedListOrThrow(long listId, long ownerId) {
    return taskListRepository.findById(listId)
        .filter(list -> list.isOwnedBy(ownerId))
        .orElseThrow(NotFoundException::new);
  }

  private Task findOwnedTaskOrThrow(long taskId, long ownerId) {
    Task task = taskRepository.findById(taskId).orElseThrow(NotFoundException::new);
    TaskList list = taskListRepository.findById(task.getListId())
        .orElseThrow(NotFoundException::new);
    if (!list.isOwnedBy(ownerId)) {
      throw new NotFoundException();
    }
    return task;
  }

  private TaskTitle validateTitle(String rawTitle) {
    try {
      return new TaskTitle(rawTitle);
    } catch (IllegalArgumentException ex) {
      throw new ValidationException(ex.getMessage());
    }
  }

  private void validatePriority(Priority priority) {
    if (priority == null) {
      throw new ValidationException("Task priority is required.");
    }
  }

  private DueDate validateOptionalDueDate(String rawDueDate) {
    try {
      return DueDate.parseOptionalFutureOrToday(rawDueDate, LocalDate.now(clock));
    } catch (IllegalArgumentException ex) {
      throw new ValidationException(ex.getMessage());
    }
  }
}
