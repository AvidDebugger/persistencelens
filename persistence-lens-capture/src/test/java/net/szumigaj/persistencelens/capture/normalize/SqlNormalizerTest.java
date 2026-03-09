package net.szumigaj.persistencelens.capture.normalize;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@DisplayName("SqlNormalizer")
class SqlNormalizerTest {

  private final SqlNormalizer normalizer = new SqlNormalizer();

  @Nested
  @DisplayName("normalize - whitespace")
  class NormalizeWhitespace {

    @ParameterizedTest
    @MethodSource("whitespaceNormalizationCases")
    void shouldNormalizeWhitespaceCorrectly(String sql, String expected) {
      assertThat(normalizer.normalize(sql)).isEqualTo(expected);
    }

    static Stream<Arguments> whitespaceNormalizationCases() {
      return Stream.of(
          Arguments.of("SELECT   *   FROM   users", "SELECT * FROM users"),
          Arguments.of("SELECT\n\t*\nFROM\n\tusers", "SELECT * FROM users"),
          Arguments.of("  SELECT * FROM users  ", "SELECT * FROM users"));
    }

    @Test
    void shouldProduceSameResultWhenSameSqlIsNormalizedTwice() {
      // GIVEN
      String sql = "SELECT id FROM orders WHERE status = 'PENDING'";

      // WHEN
      String first = normalizer.normalize(sql);
      String second = normalizer.normalize(sql);

      // THEN
      assertThat(first).isEqualTo(second);
    }

    @Test
    void shouldProduceSameResultWhenWhitespaceFormattingDiffers() {
      // GIVEN
      String sql1 = "SELECT  *  FROM  users  WHERE  id  =  1";
      String sql2 = "SELECT * FROM users WHERE id = 1";

      // WHEN
      String norm1 = normalizer.normalize(sql1);
      String norm2 = normalizer.normalize(sql2);

      // THEN
      assertThat(norm1).isEqualTo(norm2);
    }
  }

  @Nested
  @DisplayName("normalize - empty input")
  class NormalizeEmptyInput {

    @Test
    void shouldReturnEmptyStringWhenSqlIsNull() {
      // WHEN / THEN
      assertThat(normalizer.normalize(null)).isEmpty();
    }

    @Test
    void shouldReturnEmptyStringWhenSqlIsBlank() {
      // GIVEN
      String sql = "   ";

      // WHEN / THEN
      assertThat(normalizer.normalize(sql)).isEmpty();
    }
  }

  @Nested
  @DisplayName("normalize - literal replacement")
  class NormalizeLiterals {

    @ParameterizedTest
    @MethodSource("literalReplacementCases")
    void shouldNormalizeLiteralsCorrectly(String sql, String expected) {
      assertThat(normalizer.normalize(sql)).isEqualTo(expected);
    }

    static Stream<Arguments> literalReplacementCases() {
      return Stream.of(
          Arguments.of(
              "SELECT * FROM users WHERE name = 'Alice'", "SELECT * FROM users WHERE name = ?"),
          Arguments.of(
              "SELECT * FROM users WHERE role = \"admin\"", "SELECT * FROM users WHERE role = ?"),
          Arguments.of("SELECT * FROM orders WHERE id = 42", "SELECT * FROM orders WHERE id = ?"),
          Arguments.of(
              "SELECT * FROM products WHERE price = 19.99",
              "SELECT * FROM products WHERE price = ?"),
          Arguments.of("SELECT * FROM users WHERE id = 1", "SELECT * FROM users WHERE id = ?"),
          Arguments.of("SELECT * FROM users WHERE id = 999", "SELECT * FROM users WHERE id = ?"),
          Arguments.of(
              "SELECT * FROM orders WHERE id = 1 AND status = 'ACTIVE'",
              "SELECT * FROM orders WHERE id = ? AND status = ?"),
          Arguments.of("SELECT * FROM t WHERE x = 'it\\'s'", "SELECT * FROM t WHERE x = ?"),
          Arguments.of("SELECT * FROM t WHERE x = 'it''s'", "SELECT * FROM t WHERE x = ?"),
          Arguments.of("SELECT * FROM t WHERE x = \"a\"\"b\"", "SELECT * FROM t WHERE x = ?"),
          Arguments.of(
              "SELECT * FROM users WHERE id = ? AND name = 'Alice'",
              "SELECT * FROM users WHERE id = ? AND name = ?"),
          Arguments.of("SELECT * FROM t WHERE x = -1", "SELECT * FROM t WHERE x = -?"),
          Arguments.of("SELECT id1, col2 FROM users", "SELECT id1, col2 FROM users"));
    }
  }
}
