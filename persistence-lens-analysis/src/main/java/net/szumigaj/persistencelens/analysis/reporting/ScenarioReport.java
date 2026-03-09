package net.szumigaj.persistencelens.analysis.reporting;

import java.util.Collections;
import java.util.List;
import net.szumigaj.persistencelens.analysis.finding.NPlusOneFinding;
import net.szumigaj.persistencelens.core.scenario.ScenarioContext;
import net.szumigaj.persistencelens.core.scenario.ScenarioSnapshot;

/**
 * Immutable report summarizing scenario activity and analysis results.
 *
 * @param context the scenario context
 * @param eventCount number of SQL events in the scenario
 * @param nPlusOneFindings findings from N+1 detection
 */
public record ScenarioReport(
    ScenarioContext context, int eventCount, List<NPlusOneFinding> nPlusOneFindings) {

  /** Creates a report from a scenario snapshot and optional findings. */
  public static ScenarioReport from(
      ScenarioSnapshot snapshot, List<NPlusOneFinding> nPlusOneFindings) {
    if (snapshot == null) {
      throw new IllegalArgumentException("snapshot must not be null");
    }
    return new ScenarioReport(
        snapshot.context(),
        snapshot.events().size(),
        nPlusOneFindings == null ? List.of() : List.copyOf(nPlusOneFindings));
  }

  /** Compact constructor. */
  public ScenarioReport {
    if (context == null) {
      throw new IllegalArgumentException("context must not be null");
    }
    nPlusOneFindings =
        nPlusOneFindings == null
            ? List.of()
            : Collections.unmodifiableList(List.copyOf(nPlusOneFindings));
  }
}
