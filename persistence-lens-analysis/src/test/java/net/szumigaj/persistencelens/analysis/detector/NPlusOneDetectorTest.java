package net.szumigaj.persistencelens.analysis.detector;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNoException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Arrays;
import java.util.List;
import net.szumigaj.persistencelens.analysis.finding.NPlusOneFinding;
import net.szumigaj.persistencelens.core.model.SqlExecutionEvent;
import net.szumigaj.persistencelens.core.model.SqlFingerprint;
import net.szumigaj.persistencelens.core.scenario.ScenarioContext;
import net.szumigaj.persistencelens.core.scenario.ScenarioSnapshot;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

@DisplayName("NPlusOneDetector")
class NPlusOneDetectorTest {

  private static final String USERS_BY_ID_SQL = "SELECT * FROM users WHERE id = ?";
  private static final String ORDERS_BY_USER_ID_SQL = "SELECT * FROM orders WHERE user_id = ?";

  private final NPlusOneDetector detector = new NPlusOneDetector();
  private final ScenarioContext context = new ScenarioContext("scenario-1", "Test scenario");

  private SqlExecutionEvent usersByIdEvent(long id, long sequenceIndex) {
    String rawSql = "SELECT * FROM users WHERE id = " + id;
    return new SqlExecutionEvent(
        rawSql, USERS_BY_ID_SQL, SqlFingerprint.of(USERS_BY_ID_SQL), context, 0, sequenceIndex);
  }

  private ScenarioSnapshot snapshotOf(SqlExecutionEvent... events) {
    return new ScenarioSnapshot(context, Arrays.asList(events));
  }

  @Nested
  @DisplayName("constructor - validation")
  class ConstructorValidation {

    @Test
    void shouldThrowIllegalArgumentExceptionWhenThresholdIsBelowTwo() {
      // WHEN / THEN
      assertThatThrownBy(() -> new NPlusOneDetector(0))
          .isInstanceOf(IllegalArgumentException.class)
          .hasMessageContaining("repetitionThreshold must be >= 2");
      assertThatThrownBy(() -> new NPlusOneDetector(1))
          .isInstanceOf(IllegalArgumentException.class)
          .hasMessageContaining("repetitionThreshold must be >= 2");
    }

    @Test
    void shouldAcceptThresholdWhenTwoOrAbove() {
      // GIVEN / WHEN
      assertThatNoException().isThrownBy(() -> new NPlusOneDetector(2));
      assertThatNoException().isThrownBy(() -> new NPlusOneDetector(3));
    }

    @Test
    void shouldBehaveLikeThresholdTwoWhenDefaultConstructorUsed() {
      // GIVEN - same scenario for both detectors
      ScenarioSnapshot snapshot =
          snapshotOf(usersByIdEvent(1, 0), usersByIdEvent(2, 1), usersByIdEvent(3, 2));

      // WHEN
      List<NPlusOneFinding> defaultFindings = new NPlusOneDetector().detect(snapshot);
      List<NPlusOneFinding> explicitFindings = new NPlusOneDetector(2).detect(snapshot);

      // THEN - equivalent results
      assertThat(defaultFindings).hasSize(1);
      assertThat(explicitFindings).hasSize(1);
      assertThat(defaultFindings.getFirst().executionCount())
          .isEqualTo(explicitFindings.getFirst().executionCount());
    }
  }

  @Nested
  @DisplayName("detect")
  class Detect {

    @Test
    void shouldDetectRepeatedQueryWhenSameQueryExecutedMultipleTimes() {
      // GIVEN
      SqlExecutionEvent e0 = usersByIdEvent(1, 0);
      SqlExecutionEvent e1 = usersByIdEvent(2, 1);
      SqlExecutionEvent e2 = usersByIdEvent(3, 2);
      ScenarioSnapshot snapshot = snapshotOf(e0, e1, e2);

      // WHEN
      List<NPlusOneFinding> findings = detector.detect(snapshot);

      // THEN
      assertThat(findings).hasSize(1);
      NPlusOneFinding finding = findings.getFirst();
      assertThat(finding.normalizedSql()).isEqualTo(USERS_BY_ID_SQL);
      assertThat(finding.executionCount()).isEqualTo(3);
      assertThat(finding.fingerprint()).isEqualTo(SqlFingerprint.of(USERS_BY_ID_SQL));
      assertThat(finding.events()).containsExactly(e0, e1, e2);
    }

    @Test
    void shouldReportNoFindingsWhenQueryExecutedOnlyOnce() {
      // GIVEN
      ScenarioSnapshot snapshot = snapshotOf(usersByIdEvent(1, 0));

      // WHEN
      List<NPlusOneFinding> findings = detector.detect(snapshot);

      // THEN
      assertThat(findings).isEmpty();
    }

    @Test
    void shouldReportNoFindingsWhenRepetitionCountIsBelowThreshold() {
      // GIVEN
      NPlusOneDetector customDetector = new NPlusOneDetector(3);
      ScenarioSnapshot snapshot = snapshotOf(usersByIdEvent(1, 0), usersByIdEvent(2, 1));

      // WHEN
      List<NPlusOneFinding> findings = customDetector.detect(snapshot);

      // THEN
      assertThat(findings).isEmpty();
    }

    @Test
    void shouldReportFindingWithThresholdTwoButNotWithThresholdThreeWhenExactlyTwoRepetitions() {
      // GIVEN - exactly 2 repetitions of same query
      ScenarioSnapshot snapshot = snapshotOf(usersByIdEvent(1, 0), usersByIdEvent(2, 1));

      // WHEN
      List<NPlusOneFinding> findingsWithThreshold2 = new NPlusOneDetector(2).detect(snapshot);
      List<NPlusOneFinding> findingsWithThreshold3 = new NPlusOneDetector(3).detect(snapshot);

      // THEN
      assertThat(findingsWithThreshold2).hasSize(1);
      assertThat(findingsWithThreshold3).isEmpty();
    }

    @Test
    void shouldDetectRepeatedQueryWhenRepetitionCountEqualsCustomThreshold() {
      // GIVEN
      NPlusOneDetector customDetector = new NPlusOneDetector(3);
      ScenarioSnapshot snapshot =
          snapshotOf(usersByIdEvent(1, 0), usersByIdEvent(2, 1), usersByIdEvent(3, 2));

      // WHEN
      List<NPlusOneFinding> findings = customDetector.detect(snapshot);

      // THEN
      assertThat(findings).hasSize(1);
      assertThat(findings.getFirst().executionCount()).isEqualTo(3);
    }

    @Test
    void shouldGroupInterleavedRepeatedQueriesByFingerprintInFirstSeenOrder() {
      // GIVEN - users first at 0, orders first at 1; findings ordered by first occurrence
      SqlExecutionEvent u1 = usersByIdEvent(1, 0);
      SqlExecutionEvent o1 = ordersByUserIdEvent(1, 1);
      SqlExecutionEvent u2 = usersByIdEvent(2, 2);
      SqlExecutionEvent o2 = ordersByUserIdEvent(2, 3);
      SqlExecutionEvent u3 = usersByIdEvent(3, 4);
      ScenarioSnapshot snapshot = snapshotOf(u1, o1, u2, o2, u3);

      // WHEN
      List<NPlusOneFinding> findings = detector.detect(snapshot);

      // THEN - deterministic order: users (first at 0), orders (first at 1)
      assertThat(findings).hasSize(2);
      assertThat(findings)
          .extracting(NPlusOneFinding::normalizedSql)
          .containsExactly(USERS_BY_ID_SQL, ORDERS_BY_USER_ID_SQL);
      assertThat(findings.get(0).fingerprint()).isEqualTo(SqlFingerprint.of(USERS_BY_ID_SQL));
      assertThat(findings.get(0).events()).containsExactly(u1, u2, u3);
      assertThat(findings.get(0).executionCount()).isEqualTo(3);
      assertThat(findings.get(1).fingerprint()).isEqualTo(SqlFingerprint.of(ORDERS_BY_USER_ID_SQL));
      assertThat(findings.get(1).events()).containsExactly(o1, o2);
      assertThat(findings.get(1).executionCount()).isEqualTo(2);
    }

    @Test
    void shouldDetectMultipleDistinctRepeatedQueriesInFirstSeenOrder() {
      // GIVEN - users first at 0, orders first at 2
      ScenarioSnapshot snapshot =
          snapshotOf(
              usersByIdEvent(1, 0),
              usersByIdEvent(2, 1),
              ordersByUserIdEvent(1, 2),
              ordersByUserIdEvent(2, 3));

      // WHEN
      List<NPlusOneFinding> findings = detector.detect(snapshot);

      // THEN - deterministic order: users, orders
      assertThat(findings).hasSize(2);
      assertThat(findings)
          .extracting(NPlusOneFinding::normalizedSql)
          .containsExactly(USERS_BY_ID_SQL, ORDERS_BY_USER_ID_SQL);
    }

    @Test
    void shouldReturnEmptyListWhenSnapshotIsNull() {
      // WHEN / THEN
      assertThat(detector.detect(null)).isEmpty();
    }

    @Test
    void shouldReturnEmptyListWhenScenarioHasNoEvents() {
      // GIVEN
      ScenarioSnapshot snapshot = snapshotOf();

      // WHEN / THEN
      assertThat(detector.detect(snapshot)).isEmpty();
    }
  }

  @Nested
  @DisplayName("NPlusOneFinding - immutability")
  class NPlusOneFindingImmutability {

    @Test
    void shouldReturnUnmodifiableEventsListWhenFindingIsRetrieved() {
      // GIVEN
      SqlExecutionEvent e0 = usersByIdEvent(1, 0);
      SqlExecutionEvent e1 = usersByIdEvent(2, 1);
      ScenarioSnapshot snapshot = snapshotOf(e0, e1);

      // WHEN
      List<NPlusOneFinding> findings = detector.detect(snapshot);

      // THEN
      assertThat(findings).hasSize(1);
      assertThatThrownBy(() -> findings.getFirst().events().add(e0))
          .isInstanceOf(UnsupportedOperationException.class);
    }
  }

  private SqlExecutionEvent ordersByUserIdEvent(long userId, long sequenceIndex) {
    String rawSql = "SELECT * FROM orders WHERE user_id = " + userId;
    return new SqlExecutionEvent(
        rawSql,
        ORDERS_BY_USER_ID_SQL,
        SqlFingerprint.of(ORDERS_BY_USER_ID_SQL),
        context,
        0,
        sequenceIndex);
  }
}
