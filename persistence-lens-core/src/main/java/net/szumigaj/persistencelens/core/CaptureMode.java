package net.szumigaj.persistencelens.core;

/**
 * Defines how SQL execution events are captured at runtime.
 *
 * <ul>
 *   <li>{@link #OFF} - No capture; events are not recorded.
 *   <li>{@link #SAMPLED} - Capture a subset of events according to a sample rate.
 *   <li>{@link #DIAGNOSTIC} - Capture all events for full diagnostics.
 * </ul>
 */
public enum CaptureMode {
  /** No SQL events are captured. */
  OFF,

  /** A sampled subset of SQL events is captured based on configured sample rate. */
  SAMPLED,

  /** All SQL events are captured for full diagnostic analysis. */
  DIAGNOSTIC
}
