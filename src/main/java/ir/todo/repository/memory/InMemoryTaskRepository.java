package ir.todo.repository.memory;

import ir.todo.model.*;
import ir.todo.repository.TaskRepository;
import java.util.*;

/**
 * In-memory implementation of {@link TaskRepository}.
 */
public class InMemoryTaskRepository implements TaskRepository {
  private final Map<Long, Task> storage = new HashMap<>();
  private long sequence = 1;

  @Override
  public long nextId() {
    return sequence++;
  }

  @Override
  public Task save(Task task) {
    if (task == null) {
      throw new IllegalArgumentException("Task cannot be null.");
    }
    storage.put(task.getId(), task);
    return task;
  }

  @Override
  public Optional<Task> findById(long id) {
    return Optional.ofNullable(storage.get(id));
  }

  @Override
  public List<Task> findAllByListId(long listId) {
    return storage.values().stream()
        .filter(task -> task.getListId() == listId)
        .sorted(Comparator.comparingLong(Task::getId))
        .toList();
  }

  @Override
  public List<Task> findAllByListIds(Set<Long> listIds) {
    if (listIds == null) {
      throw new IllegalArgumentException("List ID set cannot be null.");
    }
    if (listIds.isEmpty()) {
      return List.of();
    }
    return storage.values().stream()
        .filter(task -> listIds.contains(task.getListId()))
        .toList();
  }

  @Override
  public int countByListId(long listId) {
    return (int) storage.values().stream()
        .filter(task -> task.getListId() == listId)
        .count();
  }

  @Override
  public int countIncompleteByListId(long listId) {
    return (int) storage.values().stream()
        .filter(task -> task.getListId() == listId && task.getStatus() == TaskStatus.PENDING)
        .count();
  }

  @Override
  public boolean deleteById(long id) {
    return storage.remove(id) != null;
  }
}
