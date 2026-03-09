package net.szumigaj.persistencelens.capture.publish;

import net.szumigaj.persistencelens.core.model.SqlExecutionEvent;

/**
 * Interface for publishing SQL execution events to subscribers.
 *
 * <p>Implementations may buffer, sample, or forward events to analysis components.
 */
@FunctionalInterface
public interface SqlEventPublisher {

  /**
   * Publishes a SQL execution event.
   *
   * @param event the event to publish
   */
  void publish(SqlExecutionEvent event);
}
