package net.szumigaj.persistencelens.scenario;

import java.util.Collections;
import java.util.List;
import net.szumigaj.persistencelens.capture.SqlExecutionEvent;

/**
 * Immutable snapshot of a scenario and its captured SQL events.
 *
 * @param context the scenario context
 * @param events the events captured within this scenario, in order
 */
public record ScenarioSnapshot(ScenarioContext context, List<SqlExecutionEvent> events) {

  /** Creates a snapshot with an unmodifiable copy of the events list. */
  public ScenarioSnapshot {
    if (context == null) {
      throw new IllegalArgumentException("context must not be null");
    }
    events = events == null ? List.of() : Collections.unmodifiableList(List.copyOf(events));
  }
}
