package net.szumigaj.persistencelens.analysis.finding;

/**
 * Marker interface for analysis findings.
 *
 * <p>Implementations represent specific diagnostic results such as N+1 query patterns.
 */
public interface DiagnosticFinding {

  /**
   * Returns the severity of this finding.
   *
   * @return the diagnostic severity
   */
  DiagnosticSeverity severity();
}
