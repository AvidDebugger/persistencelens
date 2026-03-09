package net.szumigaj.persistencelens.analysis.reporting;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.szumigaj.persistencelens.analysis.finding.NPlusOneFinding;
import net.szumigaj.persistencelens.core.model.SqlExecutionEvent;
import net.szumigaj.persistencelens.core.model.SqlFingerprint;
import net.szumigaj.persistencelens.core.scenario.ScenarioContext;
import net.szumigaj.persistencelens.core.scenario.ScenarioSnapshot;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

@DisplayName("ScenarioReport")
class ScenarioReportTest {

  private static final String USERS_BY_ID_SQL = "SELECT * FROM users WHERE id = ?";
  private static final String ORDERS_BY_USER_ID_SQL = "SELECT * FROM orders WHERE user_id = ?";

  private final ScenarioContext context = new ScenarioContext("scenario-1", "Test scenario");
  private final ScenarioSnapshot snapshot = snapshotWithTwoUsersByIdEvents();

  @Nested
  @DisplayName("from")
  class From {

    @Test
    void shouldMapContextEventCountAndFindingsWhenFromSnapshotWithFindings() {
      // GIVEN
      NPlusOneFinding finding = nPlusOneFindingForUsersById();

      // WHEN
      ScenarioReport report = ScenarioReport.from(snapshot, List.of(finding));

      // THEN
      assertThat(report.context()).isEqualTo(context);
      assertThat(report.eventCount()).isEqualTo(2);
      assertThat(report.nPlusOneFindings()).containsExactly(finding);
    }

    @Test
    void shouldReturnEmptyFindingsWhenFindingsParameterIsNull() {
      // WHEN
      ScenarioReport report = ScenarioReport.from(snapshot, null);

      // THEN
      assertThat(report.context()).isEqualTo(context);
      assertThat(report.eventCount()).isEqualTo(2);
      assertThat(report.nPlusOneFindings()).isEmpty();
    }

    @Test
    void shouldThrowIllegalArgumentExceptionWhenSnapshotIsNull() {
      // WHEN / THEN
      assertThatThrownBy(() -> ScenarioReport.from(null, Collections.emptyList()))
          .isInstanceOf(IllegalArgumentException.class)
          .hasMessageContaining("snapshot must not be null");
    }

    @Test
    void shouldMapEventCountToZeroWhenSnapshotHasNoEvents() {
      // GIVEN
      ScenarioSnapshot emptySnapshot = new ScenarioSnapshot(context, List.of());

      // WHEN
      ScenarioReport report = ScenarioReport.from(emptySnapshot, List.of());

      // THEN
      assertThat(report.context()).isEqualTo(context);
      assertThat(report.eventCount()).isZero();
      assertThat(report.nPlusOneFindings()).isEmpty();
    }

    @Test
    void shouldPreserveFindingsOrderWhenMultipleFindingsSupplied() {
      // GIVEN
      NPlusOneFinding finding1 = nPlusOneFindingForUsersById();
      NPlusOneFinding finding2 = nPlusOneFindingForOrdersByUserId();
      List<NPlusOneFinding> findings = List.of(finding1, finding2);

      // WHEN
      ScenarioReport report = ScenarioReport.from(snapshot, findings);

      // THEN
      assertThat(report.nPlusOneFindings()).containsExactly(finding1, finding2);
    }
  }

  @Nested
  @DisplayName("constructor validation")
  class ConstructorValidation {

    @Test
    void shouldThrowIllegalArgumentExceptionWhenContextIsNull() {
      // WHEN / THEN
      assertThatThrownBy(() -> new ScenarioReport(null, 0, Collections.emptyList()))
          .isInstanceOf(IllegalArgumentException.class)
          .hasMessageContaining("context must not be null");
    }

    @Test
    void shouldReturnEmptyFindingsWhenFindingsParameterIsNull() {
      // WHEN
      ScenarioReport report = new ScenarioReport(context, 0, null);

      // THEN
      assertThat(report.context()).isEqualTo(context);
      assertThat(report.eventCount()).isZero();
      assertThat(report.nPlusOneFindings()).isEmpty();
    }
  }

  @Nested
  @DisplayName("findings defensive copy and immutability")
  class FindingsDefensiveCopyAndImmutability {

    @Test
    void shouldReturnUnmodifiableFindingsListWhenReportIsCreated() {
      // GIVEN
      NPlusOneFinding finding = nPlusOneFindingForUsersById();
      ScenarioReport report = ScenarioReport.from(snapshot, List.of(finding));

      // WHEN / THEN
      assertThatThrownBy(() -> report.nPlusOneFindings().add(finding))
          .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void shouldReturnUnchangedFindingsWhenOriginalListIsModifiedAfterCreation() {
      // GIVEN
      NPlusOneFinding finding = nPlusOneFindingForUsersById();
      List<NPlusOneFinding> mutable = new ArrayList<>(List.of(finding));
      ScenarioReport report = ScenarioReport.from(snapshot, mutable);

      // WHEN
      mutable.add(finding);

      // THEN
      assertThat(report.nPlusOneFindings()).hasSize(1);
    }

    @Test
    void shouldThrowNullPointerExceptionWhenFindingsListContainsNull() {
      // GIVEN
      NPlusOneFinding finding = nPlusOneFindingForUsersById();
      List<NPlusOneFinding> withNull = new ArrayList<>();
      withNull.add(finding);
      withNull.add(null);

      // WHEN / THEN
      assertThatThrownBy(() -> ScenarioReport.from(snapshot, withNull))
          .isInstanceOf(NullPointerException.class);
    }
  }

  private SqlExecutionEvent usersByIdEvent(long id, long sequenceIndex) {
    String rawSql = "SELECT * FROM users WHERE id = " + id;
    return new SqlExecutionEvent(
        rawSql, USERS_BY_ID_SQL, SqlFingerprint.of(USERS_BY_ID_SQL), context, 0, sequenceIndex);
  }

  private ScenarioSnapshot snapshotWithTwoUsersByIdEvents() {
    return new ScenarioSnapshot(context, List.of(usersByIdEvent(1, 0), usersByIdEvent(2, 1)));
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

  private NPlusOneFinding nPlusOneFindingForUsersById() {
    SqlExecutionEvent e0 = usersByIdEvent(1, 0);
    SqlExecutionEvent e1 = usersByIdEvent(2, 1);
    return new NPlusOneFinding(
        SqlFingerprint.of(USERS_BY_ID_SQL), USERS_BY_ID_SQL, 2, List.of(e0, e1));
  }

  private NPlusOneFinding nPlusOneFindingForOrdersByUserId() {
    SqlExecutionEvent e0 = ordersByUserIdEvent(1, 0);
    SqlExecutionEvent e1 = ordersByUserIdEvent(2, 1);
    return new NPlusOneFinding(
        SqlFingerprint.of(ORDERS_BY_USER_ID_SQL), ORDERS_BY_USER_ID_SQL, 2, List.of(e0, e1));
  }
}
