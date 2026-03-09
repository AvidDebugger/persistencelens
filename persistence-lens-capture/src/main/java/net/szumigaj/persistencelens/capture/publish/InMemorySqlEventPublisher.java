package net.szumigaj.persistencelens.capture.publish;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import net.szumigaj.persistencelens.core.model.SqlExecutionEvent;

/**
 * Thread-safe in-memory implementation of {@link SqlEventPublisher}.
 *
 * <p>Stores all published events for later inspection, useful in tests and early diagnostic
 * scenarios.
 */
public final class InMemorySqlEventPublisher implements SqlEventPublisher {

  private final List<SqlExecutionEvent> events = new CopyOnWriteArrayList<>();

  @Override
  public void publish(SqlExecutionEvent event) {
    if (event != null) {
      events.add(event);
    }
  }

  /**
   * Returns an unmodifiable view of all captured events.
   *
   * @return unmodifiable list of captured events
   */
  public List<SqlExecutionEvent> getEvents() {
    return Collections.unmodifiableList(new ArrayList<>(events));
  }

  /** Clears all captured events. */
  public void clear() {
    events.clear();
  }

  /**
   * Returns the number of captured events.
   *
   * @return number of captured events
   */
  public int size() {
    return events.size();
  }
}
