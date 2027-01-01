package ir.todo.service.strategy;

import ir.todo.model.OverdueTaskView;
import java.util.Comparator;

/**
 * Strategy abstraction for ordering overdue tasks (OCP).
 */
public interface OverdueTaskSortStrategy {
  /**
   * Provides the comparator used to order overdue task views.
   *
   * @return a non-null comparator for {@link OverdueTaskView}.
   */
  Comparator<OverdueTaskView> comparator();
}
