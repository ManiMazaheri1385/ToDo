package ir.todo.service;

import ir.todo.model.*;
import ir.todo.model.exception.*;
import ir.todo.repository.*;
import ir.todo.service.port.TaskListOperations;
import java.time.*;
import java.util.*;

/**
 * Application service responsible for task list creation, overview, and deletion (US4–US6).
 */
public class TaskListService implements TaskListOperations {
  private final TaskListRepository taskListRepository;
  private final TaskRepository taskRepository;
  private final SessionContext sessionContext;
  private final Clock clock;

  /**
   * Creates a task list service with constructor-injected repository contracts (DIP).
   *
   * @param taskListRepository repository contract for task list persistence.
   * @param taskRepository repository contract for querying task counts.
   * @param sessionContext session state holder.
   * @param clock clock for list creation timestamps.
   */
  public TaskListService(
      TaskListRepository taskListRepository,
      TaskRepository taskRepository,
      SessionContext sessionContext,
      Clock clock) {
    this.taskListRepository = Objects.requireNonNull(taskListRepository, "taskListRepository");
    this.taskRepository = Objects.requireNonNull(taskRepository, "taskRepository");
    this.sessionContext = Objects.requireNonNull(sessionContext, "sessionContext");
    this.clock = Objects.requireNonNull(clock, "clock");
  }

  @Override
  public TaskList createList(String rawName) {
    User current = sessionContext.requireCurrentUser();
    ListName name;
    try {
      name = new ListName(rawName);
    } catch (IllegalArgumentException ex) {
      throw new ValidationException(ex.getMessage());
    }
    if (taskListRepository.existsByOwnerIdAndName(current.getId(), name)) {
      throw new DuplicateException("You already have a list with this name.");
    }
    TaskList list = new TaskList(
        taskListRepository.nextId(), current.getId(), name, LocalDateTime.now(clock));
    return taskListRepository.save(list);
  }

  @Override
  public List<TaskListSummary> getMyLists() {
    User current = sessionContext.requireCurrentUser();
    return taskListRepository.findAllByOwnerId(current.getId()).stream()
        .map(list -> new TaskListSummary(
            list.getId(),
            list.getName().getValue(),
            taskRepository.countIncompleteByListId(list.getId())))
        .toList();
  }

  @Override
  public void deleteList(long listId) {
    User current = sessionContext.requireCurrentUser();
    TaskList list = taskListRepository.findById(listId)
        .filter(found -> found.isOwnedBy(current.getId()))
        .orElseThrow(NotFoundException::new);

    if (taskRepository.countByListId(list.getId()) > 0) {
      throw new BusinessRuleException(
          "Non-empty list cannot be deleted; even a completed task prevents deletion.");
    }
    taskListRepository.deleteById(list.getId());
  }
}
