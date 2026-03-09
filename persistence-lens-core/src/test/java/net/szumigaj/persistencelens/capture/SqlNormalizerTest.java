package net.szumigaj.persistencelens.capture;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

@DisplayName("SqlNormalizer")
class SqlNormalizerTest {

  private final SqlNormalizer normalizer = new SqlNormalizer();

  @Nested
  @DisplayName("normalize - whitespace")
  class NormalizeWhitespace {

    @Test
    void shouldCollapseMultipleSpacesToSingleSpaceWhenSqlHasExtraWhitespace() {
      // GIVEN
      String sql = "SELECT   *   FROM   users";

      // WHEN
      String result = normalizer.normalize(sql);

      // THEN
      assertThat(result).isEqualTo("SELECT * FROM users");
    }

    @Test
    void shouldCollapseNewlinesAndTabsToSingleSpaceWhenSqlHasMixedWhitespace() {
      // GIVEN
      String sql = "SELECT\n\t*\nFROM\n\tusers";

      // WHEN
      String result = normalizer.normalize(sql);

      // THEN
      assertThat(result).isEqualTo("SELECT * FROM users");
    }

    @Test
    void shouldTrimLeadingAndTrailingWhitespaceWhenSqlHasPadding() {
      // GIVEN
      String sql = "  SELECT * FROM users  ";

      // WHEN
      String result = normalizer.normalize(sql);

      // THEN
      assertThat(result).isEqualTo("SELECT * FROM users");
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

    @Test
    void shouldReplaceSingleQuotedStringsWithPlaceholderWhenSqlContainsLiterals() {
      // GIVEN
      String sql = "SELECT * FROM users WHERE name = 'Alice'";

      // WHEN
      String result = normalizer.normalize(sql);

      // THEN
      assertThat(result).isEqualTo("SELECT * FROM users WHERE name = ?");
    }

    @Test
    void shouldReplaceDoubleQuotedStringsWithPlaceholderWhenSqlContainsLiterals() {
      // GIVEN
      String sql = "SELECT * FROM users WHERE role = \"admin\"";

      // WHEN
      String result = normalizer.normalize(sql);

      // THEN
      assertThat(result).isEqualTo("SELECT * FROM users WHERE role = ?");
    }

    @Test
    void shouldReplaceNumericLiteralsWithPlaceholderWhenSqlContainsIntegers() {
      // GIVEN
      String sql = "SELECT * FROM orders WHERE id = 42";

      // WHEN
      String result = normalizer.normalize(sql);

      // THEN
      assertThat(result).isEqualTo("SELECT * FROM orders WHERE id = ?");
    }

    @Test
    void shouldReplaceDecimalLiteralsWithPlaceholderWhenSqlContainsDecimals() {
      // GIVEN
      String sql = "SELECT * FROM products WHERE price = 19.99";

      // WHEN
      String result = normalizer.normalize(sql);

      // THEN
      assertThat(result).isEqualTo("SELECT * FROM products WHERE price = ?");
    }

    @Test
    void shouldProduceSameNormalizedFormWhenQueriesDifferOnlyByLiterals() {
      // GIVEN
      String sql1 = "SELECT * FROM users WHERE id = 1";
      String sql2 = "SELECT * FROM users WHERE id = 999";

      // WHEN
      String norm1 = normalizer.normalize(sql1);
      String norm2 = normalizer.normalize(sql2);

      // THEN
      assertThat(norm1).isEqualTo(norm2);
    }

    @Test
    void shouldReplaceAllLiteralsWithPlaceholdersWhenSqlContainsMixedTypes() {
      // GIVEN
      String sql = "SELECT * FROM orders WHERE id = 1 AND status = 'ACTIVE'";

      // WHEN
      String result = normalizer.normalize(sql);

      // THEN
      assertThat(result).isEqualTo("SELECT * FROM orders WHERE id = ? AND status = ?");
    }

    @Test
    void shouldReplaceEscapedStringWithPlaceholderWhenSingleQuotedStringContainsBackslashEscapes() {
      // GIVEN
      String sql = "SELECT * FROM t WHERE x = 'it\\'s'";

      // WHEN
      String result = normalizer.normalize(sql);

      // THEN
      assertThat(result).isEqualTo("SELECT * FROM t WHERE x = ?");
    }

    @Test
    void shouldReplaceEscapedStringWithPlaceholderWhenSingleQuotedStringContainsDoubledQuotes() {
      // GIVEN
      String sql = "SELECT * FROM t WHERE x = 'it''s'";

      // WHEN
      String result = normalizer.normalize(sql);

      // THEN
      assertThat(result).isEqualTo("SELECT * FROM t WHERE x = ?");
    }

    @Test
    void shouldReplaceEscapedStringWithPlaceholderWhenDoubleQuotedStringContainsDoubledQuotes() {
      // GIVEN
      String sql = "SELECT * FROM t WHERE x = \"a\"\"b\"";

      // WHEN
      String result = normalizer.normalize(sql);

      // THEN
      assertThat(result).isEqualTo("SELECT * FROM t WHERE x = ?");
    }

    @Test
    void shouldReplaceLiteralsAndPreserveExistingPlaceholdersWhenSqlHasBoth() {
      // GIVEN
      String sql = "SELECT * FROM users WHERE id = ? AND name = 'Alice'";

      // WHEN
      String result = normalizer.normalize(sql);

      // THEN
      assertThat(result).isEqualTo("SELECT * FROM users WHERE id = ? AND name = ?");
    }

    @Test
    void shouldReplaceNumericPartWithPlaceholderWhenNegativeNumberLiteralPresent() {
      // GIVEN
      String sql = "SELECT * FROM t WHERE x = -1";

      // WHEN
      String result = normalizer.normalize(sql);

      // THEN
      assertThat(result).isEqualTo("SELECT * FROM t WHERE x = -?");
    }

    @Test
    void shouldNotReplaceLiteralsWhenEmbeddedInIdentifiers() {
      // GIVEN
      String sql = "SELECT id1, col2 FROM users";

      // WHEN
      String result = normalizer.normalize(sql);

      // THEN
      assertThat(result).isEqualTo("SELECT id1, col2 FROM users");
    }
  }
}
