package net.szumigaj.persistencelens.analysis.finding;

import java.util.List;
import net.szumigaj.persistencelens.core.model.SqlExecutionEvent;
import net.szumigaj.persistencelens.core.model.SqlFingerprint;

/**
 * Immutable finding for a detected N+1 pattern.
 *
 * @param fingerprint the query fingerprint
 * @param normalizedSql the normalized SQL
 * @param executionCount number of times this query was executed
 * @param events the execution events
 */
public record NPlusOneFinding(
    SqlFingerprint fingerprint,
    String normalizedSql,
    int executionCount,
    List<SqlExecutionEvent> events)
    implements DiagnosticFinding {

  /** Compact constructor. */
  public NPlusOneFinding {
    events = events == null ? List.of() : List.copyOf(events);
  }

  @Override
  public DiagnosticSeverity severity() {
    return DiagnosticSeverity.WARNING;
  }
}
