package net.szumigaj.persistencelens.analysis;

import java.util.List;
import net.szumigaj.persistencelens.analysis.finding.DiagnosticFinding;
import net.szumigaj.persistencelens.core.scenario.ScenarioSnapshot;

/**
 * Interface for analyzing scenario snapshots and producing diagnostic findings.
 *
 * <p>Implementations may detect N+1 patterns, slow queries, or other persistence-related issues.
 */
public interface ScenarioAnalyzer {

  /**
   * Analyzes a scenario snapshot and returns diagnostic findings.
   *
   * @param snapshot the scenario snapshot to analyze
   * @return list of findings; never null
   */
  List<DiagnosticFinding> analyze(ScenarioSnapshot snapshot);
}
