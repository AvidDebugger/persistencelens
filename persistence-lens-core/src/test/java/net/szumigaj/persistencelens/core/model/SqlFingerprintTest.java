package net.szumigaj.persistencelens.core.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

@DisplayName("SqlFingerprint")
class SqlFingerprintTest {

  public static final String SELECT_FROM_USERS_WHERE_ID_QUERY = "SELECT * FROM users WHERE id = ?";
  public static final String SELECT_FROM_USERS_QUERY = "SELECT * FROM users";
  public static final String SELECT_FROM_ORDERS_QUERY = "SELECT * FROM orders";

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
      String normalized = SELECT_FROM_USERS_WHERE_ID_QUERY;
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
      String normalized = SELECT_FROM_USERS_WHERE_ID_QUERY;
      SqlFingerprint fp1 = SqlFingerprint.of(normalized);
      SqlFingerprint fp2 = SqlFingerprint.of(normalized);

      // WHEN / THEN
      assertThat(fp1).isEqualTo(fp2).hasSameHashCodeAs(fp2.hashCode());
    }

    @Test
    void shouldProduceEqualFingerprintsWhenQueriesDifferOnlyByLiterals() {
      // GIVEN - same normalized form
      String norm1 = SELECT_FROM_USERS_WHERE_ID_QUERY;
      String norm2 = SELECT_FROM_USERS_WHERE_ID_QUERY;
      SqlFingerprint fp1 = SqlFingerprint.of(norm1);
      SqlFingerprint fp2 = SqlFingerprint.of(norm2);

      // WHEN / THEN
      assertThat(fp1).isEqualTo(fp2);
    }

    @Test
    void shouldProduceDifferentFingerprintsWhenQueriesDiffer() {
      // GIVEN
      String norm1 = SELECT_FROM_USERS_QUERY;
      String norm2 = SELECT_FROM_ORDERS_QUERY;
      SqlFingerprint fp1 = SqlFingerprint.of(norm1);
      SqlFingerprint fp2 = SqlFingerprint.of(norm2);

      // WHEN / THEN
      assertThat(fp1).isNotEqualTo(fp2);
      assertThat(fp1.hashCode()).isNotEqualTo(fp2.hashCode());
    }

    @Test
    void shouldProduceEqualFingerprintsWhenNormalizedValueIsSameFromDistinctStringInstances() {
      // GIVEN
      String norm1 = new String(SELECT_FROM_USERS_WHERE_ID_QUERY);
      String norm2 = new String(SELECT_FROM_USERS_WHERE_ID_QUERY);
      SqlFingerprint fp1 = SqlFingerprint.of(norm1);
      SqlFingerprint fp2 = SqlFingerprint.of(norm2);

      // WHEN / THEN
      assertThat(fp1).isEqualTo(fp2).hasSameHashCodeAs(fp2.hashCode());
    }

    @Test
    void shouldBeEqualToItselfWhenComparedForEquality() {
      // GIVEN
      SqlFingerprint fp = SqlFingerprint.of(SELECT_FROM_USERS_QUERY);

      // WHEN / THEN
      assertThat(fp).isEqualTo(fp);
    }

    @Test
    void shouldBeEqualBothWaysWhenBothHaveSameNormalizedSql() {
      // GIVEN
      SqlFingerprint fp1 = SqlFingerprint.of(SELECT_FROM_USERS_QUERY);
      SqlFingerprint fp2 = SqlFingerprint.of(SELECT_FROM_USERS_QUERY);

      // WHEN / THEN
      assertThat(fp1).isEqualTo(fp2);
      assertThat(fp2).isEqualTo(fp1);
    }

    @Test
    void shouldPreserveEqualityTransitivelyWhenThreeFingerprintsHaveSameValue() {
      // GIVEN
      SqlFingerprint fp1 = SqlFingerprint.of(SELECT_FROM_USERS_QUERY);
      SqlFingerprint fp2 = SqlFingerprint.of(SELECT_FROM_USERS_QUERY);
      SqlFingerprint fp3 = SqlFingerprint.of(SELECT_FROM_USERS_QUERY);

      // WHEN / THEN
      assertThat(fp1).isEqualTo(fp2);
      assertThat(fp2).isEqualTo(fp3);
      assertThat(fp1).isEqualTo(fp3);
    }

    @Test
    void shouldNotBeEqualToNullWhenCompared() {
      // GIVEN
      SqlFingerprint fp = SqlFingerprint.of(SELECT_FROM_USERS_QUERY);

      // WHEN / THEN
      assertThat(fp).isNotEqualTo(null);
    }

    @Test
    void shouldNotBeEqualToUnrelatedTypeWhenCompared() {
      // GIVEN
      SqlFingerprint fp = SqlFingerprint.of(SELECT_FROM_USERS_QUERY);

      // WHEN / THEN
      assertThat(fp).isNotEqualTo(SELECT_FROM_USERS_QUERY);
    }
  }

  @Nested
  @DisplayName("toString")
  class ToString {

    @Test
    void shouldIncludeNormalizedSqlInToStringWhenConvertedToString() {
      // GIVEN
      SqlFingerprint fp = SqlFingerprint.of(SELECT_FROM_USERS_QUERY);

      // WHEN / THEN
      assertThat(fp).hasToString("SqlFingerprint[SELECT * FROM users]");
    }
  }
}
