package ir.todo.repository.memory;

import ir.todo.model.*;
import ir.todo.repository.TaskListRepository;
import java.util.*;

/**
 * In-memory implementation of {@link TaskListRepository}.
 */
public class InMemoryTaskListRepository implements TaskListRepository {
  private final Map<Long, TaskList> storage = new HashMap<>();
  private long sequence = 1;

  @Override
  public long nextId() {
    return sequence++;
  }

  @Override
  public TaskList save(TaskList taskList) {
    if (taskList == null) {
      throw new IllegalArgumentException("Task list cannot be null.");
    }
    storage.put(taskList.getId(), taskList);
    return taskList;
  }

  @Override
  public Optional<TaskList> findById(long id) {
    return Optional.ofNullable(storage.get(id));
  }

  @Override
  public List<TaskList> findAllByOwnerId(long ownerId) {
    return storage.values().stream()
        .filter(list -> list.isOwnedBy(ownerId))
        .sorted(Comparator.comparingLong(TaskList::getId))
        .toList();
  }

  @Override
  public boolean existsByOwnerIdAndName(long ownerId, ListName name) {
    if (name == null) {
      throw new IllegalArgumentException("List name cannot be null.");
    }
    return storage.values().stream()
        .anyMatch(list -> list.isOwnedBy(ownerId) && list.getName().equals(name));
  }

  @Override
  public boolean deleteById(long id) {
    return storage.remove(id) != null;
  }
}
