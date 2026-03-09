package net.szumigaj.persistencelens.capture;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import net.szumigaj.persistencelens.scenario.ScenarioContext;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

@DisplayName("SqlExecutionEvent")
class SqlExecutionEventTest {

  private static final String RAW_SQL = "SELECT * FROM users WHERE id = 1";
  private static final String NORMALIZED_SQL = "SELECT * FROM users WHERE id = ?";
  private static final SqlFingerprint FINGERPRINT = SqlFingerprint.of(NORMALIZED_SQL);

  @Nested
  @DisplayName("validation")
  class Validation {

    @Test
    void rejectsNullRawSql() {
      assertThatThrownBy(() -> new SqlExecutionEvent(null, NORMALIZED_SQL, FINGERPRINT, null, 0, 0))
          .isInstanceOf(IllegalArgumentException.class)
          .hasMessageContaining("rawSql must not be null");
    }

    @Test
    void rejectsNullNormalizedSql() {
      assertThatThrownBy(() -> new SqlExecutionEvent(RAW_SQL, null, FINGERPRINT, null, 0, 0))
          .isInstanceOf(IllegalArgumentException.class)
          .hasMessageContaining("normalizedSql must not be null");
    }

    @Test
    void rejectsBlankNormalizedSql() {
      assertThatThrownBy(() -> new SqlExecutionEvent(RAW_SQL, "   ", FINGERPRINT, null, 0, 0))
          .isInstanceOf(IllegalArgumentException.class)
          .hasMessageContaining("normalizedSql must not be null or blank");
    }

    @Test
    void rejectsFingerprintMismatchWithNormalizedSql() {
      SqlFingerprint otherFingerprint = SqlFingerprint.of("SELECT * FROM orders WHERE id = ?");
      assertThatThrownBy(
              () -> new SqlExecutionEvent(RAW_SQL, NORMALIZED_SQL, otherFingerprint, null, 0, 0))
          .isInstanceOf(IllegalArgumentException.class)
          .hasMessageContaining("fingerprint.value() must match normalizedSql");
    }

    @Test
    void rejectsNullFingerprint() {
      assertThatThrownBy(() -> new SqlExecutionEvent(RAW_SQL, NORMALIZED_SQL, null, null, 0, 0))
          .isInstanceOf(IllegalArgumentException.class)
          .hasMessageContaining("fingerprint must not be null");
    }

    @Test
    void allowsNullScenarioContext() {
      SqlExecutionEvent event =
          new SqlExecutionEvent(RAW_SQL, NORMALIZED_SQL, FINGERPRINT, null, 0, 0);
      assertThat(event.scenarioContext()).isNull();
    }
  }

  @Nested
  @DisplayName("field preservation")
  class FieldPreservation {

    @Test
    void preservesAllFields() {
      ScenarioContext ctx = new ScenarioContext("scenario-1");
      SqlExecutionEvent event =
          new SqlExecutionEvent(RAW_SQL, NORMALIZED_SQL, FINGERPRINT, ctx, 12345L, 42L);
      assertThat(event.rawSql()).isEqualTo(RAW_SQL);
      assertThat(event.normalizedSql()).isEqualTo(NORMALIZED_SQL);
      assertThat(event.fingerprint()).isEqualTo(FINGERPRINT);
      assertThat(event.scenarioContext()).isEqualTo(ctx);
      assertThat(event.executionTimeNanos()).isEqualTo(12345L);
      assertThat(event.sequenceIndex()).isEqualTo(42L);
    }

    @Test
    void preservesZeroTimingAndSequence() {
      SqlExecutionEvent event =
          new SqlExecutionEvent(RAW_SQL, NORMALIZED_SQL, FINGERPRINT, null, 0, 0);
      assertThat(event.executionTimeNanos()).isZero();
      assertThat(event.sequenceIndex()).isZero();
    }
  }

  @Nested
  @DisplayName("equality and hashCode")
  class Equality {

    @Test
    void equalEventsAreEqual() {
      SqlExecutionEvent a = new SqlExecutionEvent(RAW_SQL, NORMALIZED_SQL, FINGERPRINT, null, 0, 0);
      SqlExecutionEvent b = new SqlExecutionEvent(RAW_SQL, NORMALIZED_SQL, FINGERPRINT, null, 0, 0);
      assertThat(a).isEqualTo(b);
      assertThat(a.hashCode()).isEqualTo(b.hashCode());
    }

    @Test
    void differentRawSqlProduceDifferentEvents() {
      SqlExecutionEvent a = new SqlExecutionEvent(RAW_SQL, NORMALIZED_SQL, FINGERPRINT, null, 0, 0);
      SqlExecutionEvent b =
          new SqlExecutionEvent(
              "SELECT * FROM users WHERE id = 2", NORMALIZED_SQL, FINGERPRINT, null, 0, 0);
      assertThat(a).isNotEqualTo(b);
    }

    @Test
    void notEqualToNull() {
      SqlExecutionEvent event =
          new SqlExecutionEvent(RAW_SQL, NORMALIZED_SQL, FINGERPRINT, null, 0, 0);
      assertThat(event).isNotEqualTo(null);
    }

    @Test
    void notEqualToUnrelatedType() {
      SqlExecutionEvent event =
          new SqlExecutionEvent(RAW_SQL, NORMALIZED_SQL, FINGERPRINT, null, 0, 0);
      assertThat(event).isNotEqualTo(RAW_SQL);
    }
  }
}
