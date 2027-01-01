package ir.todo.service.strategy;

import ir.todo.model.OverdueTaskView;
import java.util.Comparator;

/**
 * Default overdue ordering required by User Story 12: oldest due date first, then ascending ID.
 */
public class DueDateThenIdSortStrategy implements OverdueTaskSortStrategy {
  @Override
  public Comparator<OverdueTaskView> comparator() {
    return Comparator.comparing(OverdueTaskView::dueDate)
        .thenComparingLong(OverdueTaskView::taskId);
  }
}
