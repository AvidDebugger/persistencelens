package net.szumigaj.persistencelens.analysis.finding;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.ArrayList;
import java.util.List;
import net.szumigaj.persistencelens.core.model.SqlExecutionEvent;
import net.szumigaj.persistencelens.core.model.SqlFingerprint;
import net.szumigaj.persistencelens.core.scenario.ScenarioContext;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

@DisplayName("NPlusOneFinding")
class NPlusOneFindingTest {

  private static final String USERS_BY_ID_SQL = "SELECT * FROM users WHERE id = ?";

  private final ScenarioContext context = new ScenarioContext("scenario-1", "Test scenario");

  private SqlExecutionEvent usersByIdEvent(long id, long sequenceIndex) {
    String rawSql = "SELECT * FROM users WHERE id = " + id;
    return new SqlExecutionEvent(
        rawSql, USERS_BY_ID_SQL, SqlFingerprint.of(USERS_BY_ID_SQL), context, 0, sequenceIndex);
  }

  @Nested
  @DisplayName("constructor")
  class Constructor {

    @Test
    void shouldNormalizeEventsToEmptyListWhenEventsParameterIsNull() {
      // WHEN
      NPlusOneFinding finding =
          new NPlusOneFinding(SqlFingerprint.of(USERS_BY_ID_SQL), USERS_BY_ID_SQL, 2, null);

      // THEN
      assertThat(finding.events()).isEmpty();
    }

    @Test
    void shouldPreserveInputOrderWhenEventsListProvided() {
      // GIVEN
      SqlExecutionEvent e0 = usersByIdEvent(1, 0);
      SqlExecutionEvent e1 = usersByIdEvent(2, 1);
      SqlExecutionEvent e2 = usersByIdEvent(3, 2);

      // WHEN
      NPlusOneFinding finding =
          new NPlusOneFinding(
              SqlFingerprint.of(USERS_BY_ID_SQL), USERS_BY_ID_SQL, 3, List.of(e0, e1, e2));

      // THEN
      assertThat(finding.events()).containsExactly(e0, e1, e2);
    }

    @Test
    void shouldThrowNullPointerExceptionWhenEventsListContainsNull() {
      // GIVEN
      SqlExecutionEvent e0 = usersByIdEvent(1, 0);
      List<SqlExecutionEvent> withNull = new ArrayList<>();
      withNull.add(e0);
      withNull.add(null);

      // WHEN / THEN
      assertThatThrownBy(
              () ->
                  new NPlusOneFinding(
                      SqlFingerprint.of(USERS_BY_ID_SQL), USERS_BY_ID_SQL, 2, withNull))
          .isInstanceOf(NullPointerException.class);
    }
  }

  @Nested
  @DisplayName("events defensive copy and immutability")
  class EventsDefensiveCopyAndImmutability {

    @Test
    void shouldReturnUnmodifiableEventsListWhenEventsRetrieved() {
      // GIVEN
      SqlExecutionEvent e0 = usersByIdEvent(1, 0);
      SqlExecutionEvent e1 = usersByIdEvent(2, 1);
      NPlusOneFinding finding =
          new NPlusOneFinding(
              SqlFingerprint.of(USERS_BY_ID_SQL), USERS_BY_ID_SQL, 2, List.of(e0, e1));

      // WHEN / THEN
      assertThatThrownBy(() -> finding.events().add(e0))
          .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void shouldReturnUnchangedEventsWhenOriginalListIsModifiedAfterCreation() {
      // GIVEN
      SqlExecutionEvent e0 = usersByIdEvent(1, 0);
      SqlExecutionEvent e1 = usersByIdEvent(2, 1);
      List<SqlExecutionEvent> mutable = new ArrayList<>(List.of(e0, e1));
      NPlusOneFinding finding =
          new NPlusOneFinding(SqlFingerprint.of(USERS_BY_ID_SQL), USERS_BY_ID_SQL, 2, mutable);

      // WHEN
      mutable.add(usersByIdEvent(3, 2));

      // THEN
      assertThat(finding.events()).hasSize(2);
      assertThat(finding.events()).containsExactly(e0, e1);
    }
  }

  @Nested
  @DisplayName("severity")
  class Severity {

    @Test
    void shouldReturnWarningWhenSeverityRetrieved() {
      // GIVEN
      NPlusOneFinding finding =
          new NPlusOneFinding(SqlFingerprint.of(USERS_BY_ID_SQL), USERS_BY_ID_SQL, 2, List.of());

      // WHEN / THEN
      assertThat(finding.severity()).isEqualTo(DiagnosticSeverity.WARNING);
    }
  }
}
