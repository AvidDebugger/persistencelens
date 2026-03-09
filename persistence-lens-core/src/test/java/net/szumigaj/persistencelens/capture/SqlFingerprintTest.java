package net.szumigaj.persistencelens.capture;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

@DisplayName("SqlFingerprint")
class SqlFingerprintTest {

  private final SqlNormalizer normalizer = new SqlNormalizer();

  @Nested
  @DisplayName("of - validation")
  class Of {

    @Test
    void shouldThrowIllegalArgumentExceptionWhenNormalizedSqlIsNull() {
      // WHEN / THEN
      assertThatThrownBy(() -> SqlFingerprint.of(null))
          .isInstanceOf(IllegalArgumentException.class)
          .hasMessageContaining("normalizedSql");
    }

    @Test
    void shouldThrowIllegalArgumentExceptionWhenNormalizedSqlIsBlank() {
      // WHEN / THEN
      assertThatThrownBy(() -> SqlFingerprint.of("   "))
          .isInstanceOf(IllegalArgumentException.class)
          .hasMessageContaining("normalizedSql");
    }
  }

  @Nested
  @DisplayName("value")
  class Value {

    @Test
    void shouldReturnNormalizedSqlWhenValueIsAccessed() {
      // GIVEN
      String normalized = "SELECT * FROM users WHERE id = ?";
      SqlFingerprint fp = SqlFingerprint.of(normalized);

      // WHEN / THEN
      assertThat(fp.value()).isEqualTo(normalized);
    }
  }

  @Nested
  @DisplayName("equality and hashCode")
  class EqualityAndHashCode {

    @Test
    void shouldProduceEqualFingerprintsWhenNormalizedSqlIsSame() {
      // GIVEN
      String sql = "SELECT * FROM users WHERE id = 1";
      String normalized = normalizer.normalize(sql);
      SqlFingerprint fp1 = SqlFingerprint.of(normalized);
      SqlFingerprint fp2 = SqlFingerprint.of(normalized);

      // WHEN / THEN
      assertThat(fp1).isEqualTo(fp2);
      assertThat(fp1.hashCode()).isEqualTo(fp2.hashCode());
    }

    @Test
    void shouldProduceEqualFingerprintsWhenQueriesDifferOnlyByLiterals() {
      // GIVEN
      String sql1 = "SELECT * FROM users WHERE id = 1";
      String sql2 = "SELECT * FROM users WHERE id = 42";
      String norm1 = normalizer.normalize(sql1);
      String norm2 = normalizer.normalize(sql2);
      SqlFingerprint fp1 = SqlFingerprint.of(norm1);
      SqlFingerprint fp2 = SqlFingerprint.of(norm2);

      // WHEN / THEN
      assertThat(fp1).isEqualTo(fp2);
    }

    @Test
    void shouldProduceDifferentFingerprintsWhenQueriesDiffer() {
      // GIVEN
      String norm1 = normalizer.normalize("SELECT * FROM users");
      String norm2 = normalizer.normalize("SELECT * FROM orders");
      SqlFingerprint fp1 = SqlFingerprint.of(norm1);
      SqlFingerprint fp2 = SqlFingerprint.of(norm2);

      // WHEN / THEN
      assertThat(fp1).isNotEqualTo(fp2);
      assertThat(fp1.hashCode()).isNotEqualTo(fp2.hashCode());
    }

    @Test
    void shouldProduceEqualFingerprintsWhenNormalizedValueIsSameFromDistinctStringInstances() {
      // GIVEN
      String norm1 = new String("SELECT * FROM users WHERE id = ?");
      String norm2 = new String("SELECT * FROM users WHERE id = ?");
      SqlFingerprint fp1 = SqlFingerprint.of(norm1);
      SqlFingerprint fp2 = SqlFingerprint.of(norm2);

      // WHEN / THEN
      assertThat(fp1).isEqualTo(fp2);
      assertThat(fp1.hashCode()).isEqualTo(fp2.hashCode());
    }

    @Test
    void shouldBeEqualToItselfWhenComparedForEquality() {
      // GIVEN
      SqlFingerprint fp = SqlFingerprint.of("SELECT * FROM users");

      // WHEN / THEN
      assertThat(fp).isEqualTo(fp);
    }

    @Test
    void shouldBeEqualBothWaysWhenBothHaveSameNormalizedSql() {
      // GIVEN
      SqlFingerprint fp1 = SqlFingerprint.of("SELECT * FROM users");
      SqlFingerprint fp2 = SqlFingerprint.of("SELECT * FROM users");

      // WHEN / THEN
      assertThat(fp1).isEqualTo(fp2);
      assertThat(fp2).isEqualTo(fp1);
    }

    @Test
    void shouldPreserveEqualityTransitivelyWhenThreeFingerprintsHaveSameValue() {
      // GIVEN
      SqlFingerprint fp1 = SqlFingerprint.of("SELECT * FROM users");
      SqlFingerprint fp2 = SqlFingerprint.of("SELECT * FROM users");
      SqlFingerprint fp3 = SqlFingerprint.of("SELECT * FROM users");

      // WHEN / THEN
      assertThat(fp1).isEqualTo(fp2);
      assertThat(fp2).isEqualTo(fp3);
      assertThat(fp1).isEqualTo(fp3);
    }

    @Test
    void shouldNotBeEqualToNullWhenCompared() {
      // GIVEN
      SqlFingerprint fp = SqlFingerprint.of("SELECT * FROM users");

      // WHEN / THEN
      assertThat(fp).isNotEqualTo(null);
    }

    @Test
    void shouldNotBeEqualToUnrelatedTypeWhenCompared() {
      // GIVEN
      SqlFingerprint fp = SqlFingerprint.of("SELECT * FROM users");

      // WHEN / THEN
      assertThat(fp).isNotEqualTo("SELECT * FROM users");
    }
  }

  @Nested
  @DisplayName("toString")
  class ToString {

    @Test
    void shouldIncludeNormalizedSqlInToStringWhenConvertedToString() {
      // GIVEN
      SqlFingerprint fp = SqlFingerprint.of("SELECT * FROM users");

      // WHEN / THEN
      assertThat(fp.toString()).isEqualTo("SqlFingerprint[SELECT * FROM users]");
    }
  }
}
