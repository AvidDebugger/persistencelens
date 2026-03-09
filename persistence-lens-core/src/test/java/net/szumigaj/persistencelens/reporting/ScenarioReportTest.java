package net.szumigaj.persistencelens.reporting;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.ArrayList;
import java.util.List;
import net.szumigaj.persistencelens.analysis.NPlusOneDetector.NPlusOneFinding;
import net.szumigaj.persistencelens.capture.SqlExecutionEvent;
import net.szumigaj.persistencelens.capture.SqlFingerprint;
import net.szumigaj.persistencelens.scenario.ScenarioContext;
import net.szumigaj.persistencelens.scenario.ScenarioSnapshot;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

@DisplayName("ScenarioReport")
class ScenarioReportTest {

  private static final String USERS_BY_ID_SQL = "SELECT * FROM users WHERE id = ?";

  private final ScenarioContext context = new ScenarioContext("scenario-1", "Test scenario");
  private final ScenarioSnapshot snapshot = snapshotWithTwoUsersByIdEvents();

  private SqlExecutionEvent usersByIdEvent(long id, long sequenceIndex) {
    String rawSql = "SELECT * FROM users WHERE id = " + id;
    return new SqlExecutionEvent(
        rawSql, USERS_BY_ID_SQL, SqlFingerprint.of(USERS_BY_ID_SQL), context, 0, sequenceIndex);
  }

  private ScenarioSnapshot snapshotWithTwoUsersByIdEvents() {
    return new ScenarioSnapshot(context, List.of(usersByIdEvent(1, 0), usersByIdEvent(2, 1)));
  }

  private NPlusOneFinding nPlusOneFindingForUsersById() {
    SqlExecutionEvent e0 = usersByIdEvent(1, 0);
    SqlExecutionEvent e1 = usersByIdEvent(2, 1);
    return new NPlusOneFinding(
        SqlFingerprint.of(USERS_BY_ID_SQL), USERS_BY_ID_SQL, 2, List.of(e0, e1));
  }

  @Nested
  @DisplayName("from")
  class From {

    @Test
    void mapsContextAndEventCountCorrectly() {
      NPlusOneFinding finding = nPlusOneFindingForUsersById();
      ScenarioReport report = ScenarioReport.from(snapshot, List.of(finding));
      assertThat(report.context()).isEqualTo(context);
      assertThat(report.eventCount()).isEqualTo(2);
      assertThat(report.nPlusOneFindings()).containsExactly(finding);
    }

    @Test
    void fromSnapshotNullYieldsEmptyFindingsList() {
      ScenarioReport report = ScenarioReport.from(snapshot, null);
      assertThat(report.context()).isEqualTo(context);
      assertThat(report.eventCount()).isEqualTo(2);
      assertThat(report.nPlusOneFindings()).isEmpty();
    }

    @Test
    void fromRejectsNullSnapshot() {
      assertThatThrownBy(() -> ScenarioReport.from(null, List.of()))
          .isInstanceOf(IllegalArgumentException.class)
          .hasMessageContaining("snapshot must not be null");
    }
  }

  @Nested
  @DisplayName("constructor validation")
  class ConstructorValidation {

    @Test
    void rejectsNullContext() {
      assertThatThrownBy(() -> new ScenarioReport(null, 0, List.of()))
          .isInstanceOf(IllegalArgumentException.class)
          .hasMessageContaining("context must not be null");
    }
  }

  @Nested
  @DisplayName("findings defensive copy and immutability")
  class FindingsDefensiveCopyAndImmutability {

    @Test
    void findingsListIsUnmodifiable() {
      NPlusOneFinding finding = nPlusOneFindingForUsersById();
      ScenarioReport report = ScenarioReport.from(snapshot, List.of(finding));
      assertThatThrownBy(() -> report.nPlusOneFindings().add(finding))
          .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void findingsListIsDefensivelyCopied() {
      NPlusOneFinding finding = nPlusOneFindingForUsersById();
      List<NPlusOneFinding> mutable = new ArrayList<>(List.of(finding));
      ScenarioReport report = ScenarioReport.from(snapshot, mutable);
      mutable.add(finding);
      assertThat(report.nPlusOneFindings()).hasSize(1);
    }

    @Test
    void nullElementInFindingsListRejectedByListCopyOf() {
      NPlusOneFinding finding = nPlusOneFindingForUsersById();
      List<NPlusOneFinding> withNull = new ArrayList<>();
      withNull.add(finding);
      withNull.add(null);
      assertThatThrownBy(() -> ScenarioReport.from(snapshot, withNull))
          .isInstanceOf(NullPointerException.class);
    }
  }
}
