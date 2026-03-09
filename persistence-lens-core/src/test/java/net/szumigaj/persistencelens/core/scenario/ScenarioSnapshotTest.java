package net.szumigaj.persistencelens.core.scenario;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.szumigaj.persistencelens.core.model.SqlExecutionEvent;
import net.szumigaj.persistencelens.core.model.SqlFingerprint;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

@DisplayName("ScenarioSnapshot")
class ScenarioSnapshotTest {

  private final ScenarioContext context = new ScenarioContext("scenario-1", "Test scenario");

  @Nested
  @DisplayName("construction")
  class Construction {

    @Test
    void shouldReturnEmptyEventsWhenEventsParameterIsNull() {
      // WHEN
      ScenarioSnapshot snapshot = new ScenarioSnapshot(context, null);

      // THEN
      assertThat(snapshot.events()).isEmpty();
    }

    @Test
    void shouldReturnEmptyEventsWhenEventsListIsEmpty() {
      // WHEN
      ScenarioSnapshot snapshot = new ScenarioSnapshot(context, List.of());

      // THEN
      assertThat(snapshot.events()).isEmpty();
    }

    @Test
    void shouldPreserveEventsInOrderWhenConstructed() {
      // WHEN
      ScenarioSnapshot snapshot =
          snapshotOf(usersByIdEvent(0), usersByIdEvent(1), usersByIdEvent(2));

      // THEN
      assertThat(snapshot.events()).hasSize(3);
      assertThat(snapshot.events().get(0).sequenceIndex()).isZero();
      assertThat(snapshot.events().get(1).sequenceIndex()).isEqualTo(1);
      assertThat(snapshot.events().get(2).sequenceIndex()).isEqualTo(2);
    }
  }

  @Nested
  @DisplayName("validation")
  class Validation {

    @Test
    void shouldThrowIllegalArgumentExceptionWhenContextIsNull() {
      // WHEN / THEN
      assertThatThrownBy(() -> new ScenarioSnapshot(null, List.of()))
          .isInstanceOf(IllegalArgumentException.class)
          .hasMessageContaining("context must not be null");
    }

    @Test
    void shouldThrowNullPointerExceptionWhenEventsListContainsNull() {
      // GIVEN
      List<SqlExecutionEvent> events = new ArrayList<>();
      events.add(usersByIdEvent(0));
      events.add(null);
      events.add(usersByIdEvent(2));

      // WHEN / THEN
      assertThatThrownBy(() -> new ScenarioSnapshot(context, events))
          .isInstanceOf(NullPointerException.class);
    }
  }

  @Nested
  @DisplayName("defensive copy and immutability")
  class DefensiveCopyAndImmutability {

    @Test
    void shouldReturnUnmodifiableEventsListWhenEventsAccessed() {
      // GIVEN
      ScenarioSnapshot snapshot = snapshotOf(usersByIdEvent(0));

      // WHEN / THEN
      assertThatThrownBy(() -> snapshot.events().add(usersByIdEvent(1)))
          .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void shouldReturnUnchangedEventsWhenOriginalListIsModifiedAfterConstruction() {
      // GIVEN
      List<SqlExecutionEvent> mutable = new ArrayList<>(List.of(usersByIdEvent(0)));
      ScenarioSnapshot snapshot = new ScenarioSnapshot(context, mutable);

      // WHEN
      mutable.add(usersByIdEvent(1));

      // THEN
      assertThat(snapshot.events()).hasSize(1);
    }
  }

  @Nested
  @DisplayName("equality and hashCode")
  class Equality {

    @Test
    void shouldBeEqualWhenSnapshotsHaveSameContextAndEvents() {
      // GIVEN
      ScenarioSnapshot a = snapshotOf(usersByIdEvent(0), usersByIdEvent(1));
      ScenarioSnapshot b = snapshotOf(usersByIdEvent(0), usersByIdEvent(1));

      // WHEN / THEN
      assertThat(a).isEqualTo(b).hasSameHashCodeAs(b.hashCode());
    }

    @Test
    void shouldNotBeEqualWhenContextsDiffer() {
      // GIVEN
      SqlExecutionEvent event = usersByIdEvent(0);
      ScenarioContext otherContext = new ScenarioContext("other", "Other");
      ScenarioSnapshot a = snapshotOf(event);
      ScenarioSnapshot b = new ScenarioSnapshot(otherContext, List.of(event));

      // WHEN / THEN
      assertThat(a).isNotEqualTo(b);
    }
  }

  private SqlExecutionEvent usersByIdEvent(long sequenceIndex) {
    String normalizedSql = "SELECT * FROM users WHERE id = ?";
    return new SqlExecutionEvent(
        "SELECT * FROM users WHERE id = 1",
        normalizedSql,
        SqlFingerprint.of(normalizedSql),
        context,
        0,
        sequenceIndex);
  }

  private ScenarioSnapshot snapshotOf(SqlExecutionEvent... events) {
    return new ScenarioSnapshot(context, Arrays.asList(events));
  }
}
