package net.szumigaj.persistencelens.capture.normalize;

import java.util.regex.Pattern;

/**
 * Deterministic SQL normalizer that collapses whitespace and replaces literals with placeholders
 * for consistent fingerprinting.
 *
 * <p>Produces stable output for equivalent queries regardless of formatting or literal values.
 */
public final class SqlNormalizer {

  private static final Pattern WHITESPACE = Pattern.compile("\\s+");
  // Handles '' (SQL standard) and \' or \X (backslash escape, e.g. MySQL)
  private static final Pattern SINGLE_QUOTED_STRING = Pattern.compile("'(?:[^'\\\\]|''|\\\\.)*'");
  // Handles "" (SQL standard) and \" or \X (backslash escape)
  private static final Pattern DOUBLE_QUOTED_STRING =
      Pattern.compile("\"(?:[^\"\\\\]|\"\"|\\\\.)*\"");
  private static final Pattern NUMERIC_LITERAL = Pattern.compile("\\b\\d+\\.?\\d*\\b");

  /**
   * Normalizes SQL for fingerprinting.
   *
   * <p>Applies:
   *
   * <ul>
   *   <li>Whitespace collapse to single space
   *   <li>Trim leading/trailing whitespace
   *   <li>Replacement of single-quoted strings with ?
   *   <li>Replacement of double-quoted strings with ?
   *   <li>Replacement of numeric literals with ?
   * </ul>
   *
   * @param sql the raw SQL string
   * @return normalized SQL, or empty string if input is null/blank
   */
  public String normalize(String sql) {
    if (sql == null || sql.isBlank()) {
      return "";
    }
    String result = sql.trim();
    result = WHITESPACE.matcher(result).replaceAll(" ");
    result = SINGLE_QUOTED_STRING.matcher(result).replaceAll("?");
    result = DOUBLE_QUOTED_STRING.matcher(result).replaceAll("?");
    result = NUMERIC_LITERAL.matcher(result).replaceAll("?");
    return result.trim();
  }
}
