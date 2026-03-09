package net.szumigaj.persistencelens.analysis.finding;

/** Severity level for diagnostic findings. */
public enum DiagnosticSeverity {
  /** Informational; no action required. */
  INFO,

  /** Potential issue worth reviewing. */
  WARNING,

  /** Definite problem requiring attention. */
  ERROR
}
