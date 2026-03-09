package net.szumigaj.persistencelens.core.model;

import net.szumigaj.persistencelens.core.scenario.ScenarioContext;

/**
 * Immutable record of a single SQL execution observed at runtime.
 *
 * <p>Contains the raw SQL, normalized form, fingerprint for grouping, optional scenario context,
 * and timing metadata.
 *
 * @param rawSql the original SQL as executed
 * @param normalizedSql the normalized form (literals replaced, whitespace collapsed)
 * @param fingerprint stable fingerprint for grouping equivalent queries
 * @param scenarioContext optional scenario context, or null
 * @param executionTimeNanos approximate execution time in nanoseconds
 * @param sequenceIndex order of this event within the capture session
 */
public record SqlExecutionEvent(
    String rawSql,
    String normalizedSql,
    SqlFingerprint fingerprint,
    ScenarioContext scenarioContext,
    long executionTimeNanos,
    long sequenceIndex) {

  /** Creates an event with the given SQL and fingerprint; scenario and timing may be null/zero. */
  public SqlExecutionEvent {
    if (rawSql == null) {
      throw new IllegalArgumentException("rawSql must not be null");
    }
    if (normalizedSql == null || normalizedSql.isBlank()) {
      throw new IllegalArgumentException("normalizedSql must not be null or blank");
    }
    if (fingerprint == null) {
      throw new IllegalArgumentException("fingerprint must not be null");
    }
    if (!fingerprint.value().equals(normalizedSql)) {
      throw new IllegalArgumentException(
          "fingerprint.value() must match normalizedSql, got fingerprint="
              + fingerprint.value()
              + ", normalizedSql="
              + normalizedSql);
    }
  }
}
