package net.szumigaj.persistencelens.core.model;

import java.util.Objects;

/**
 * Value object representing a stable fingerprint of normalized SQL.
 *
 * <p>Equivalent queries (after normalization) produce identical fingerprints, enabling grouping and
 * N+1 detection.
 */
public final class SqlFingerprint {

  private final String value;

  /**
   * Creates a fingerprint from the given normalized SQL.
   *
   * <p>Identical normalized SQL always produces the same fingerprint.
   *
   * @param normalizedSql the normalized SQL string
   * @return a fingerprint for that SQL
   */
  public static SqlFingerprint of(String normalizedSql) {
    return new SqlFingerprint(normalizedSql);
  }

  private SqlFingerprint(String normalizedSql) {
    if (normalizedSql == null || normalizedSql.isBlank()) {
      throw new IllegalArgumentException("normalizedSql must not be null or blank");
    }
    this.value = normalizedSql;
  }

  /**
   * Returns the fingerprint value (the normalized SQL used for grouping).
   *
   * @return the normalized SQL string used as fingerprint
   */
  public String value() {
    return value;
  }

  @Override
  public boolean equals(Object obj) {
    if (this == obj) {
      return true;
    }
    if (obj == null || getClass() != obj.getClass()) {
      return false;
    }
    SqlFingerprint other = (SqlFingerprint) obj;
    return Objects.equals(value, other.value);
  }

  @Override
  public int hashCode() {
    return Objects.hash(value);
  }

  @Override
  public String toString() {
    return "SqlFingerprint[" + value + "]";
  }
}
