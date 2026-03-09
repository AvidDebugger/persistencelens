package net.szumigaj.persistencelens.analysis.detector;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.szumigaj.persistencelens.analysis.finding.NPlusOneFinding;
import net.szumigaj.persistencelens.core.model.SqlExecutionEvent;
import net.szumigaj.persistencelens.core.model.SqlFingerprint;
import net.szumigaj.persistencelens.core.scenario.ScenarioSnapshot;

/**
 * Detects N+1 query patterns within a scenario.
 *
 * <p>Identifies repeated execution of the same (fingerprinted) query within a scenario, which
 * typically indicates an N+1 problem.
 */
public final class NPlusOneDetector {

  private static final int DEFAULT_THRESHOLD = 2;

  private final int repetitionThreshold;

  /** Creates a detector with the default repetition threshold (2). */
  public NPlusOneDetector() {
    this(DEFAULT_THRESHOLD);
  }

  /**
   * Creates a detector with the given repetition threshold.
   *
   * @param repetitionThreshold minimum number of repetitions to report
   */
  public NPlusOneDetector(int repetitionThreshold) {
    if (repetitionThreshold < 2) {
      throw new IllegalArgumentException("repetitionThreshold must be >= 2");
    }
    this.repetitionThreshold = repetitionThreshold;
  }

  /**
   * Analyzes a scenario snapshot for N+1 patterns.
   *
   * @param snapshot the scenario snapshot
   * @return list of findings for queries that repeat beyond the threshold
   */
  public List<NPlusOneFinding> detect(ScenarioSnapshot snapshot) {
    if (snapshot == null) {
      return List.of();
    }
    Map<SqlFingerprint, List<SqlExecutionEvent>> byFingerprint = new LinkedHashMap<>();
    for (SqlExecutionEvent event : snapshot.events()) {
      SqlFingerprint fp = event.fingerprint();
      byFingerprint.computeIfAbsent(fp, k -> new ArrayList<>()).add(event);
    }
    List<NPlusOneFinding> findings = new ArrayList<>();
    for (Map.Entry<SqlFingerprint, List<SqlExecutionEvent>> entry : byFingerprint.entrySet()) {
      List<SqlExecutionEvent> events = entry.getValue();
      if (events.size() >= repetitionThreshold) {
        findings.add(
            new NPlusOneFinding(
                entry.getKey(), events.getFirst().normalizedSql(), events.size(), events));
      }
    }
    return findings;
  }
}
