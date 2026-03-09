package net.szumigaj.persistencelens.core.config;

import net.szumigaj.persistencelens.core.CaptureMode;

/**
 * Immutable runtime configuration for SQL capture behavior.
 *
 * <p>Controls whether capture is enabled, which mode is active, and sampling parameters when using
 * {@link CaptureMode#SAMPLED}.
 *
 * @param captureMode the capture mode (OFF, SAMPLED, or DIAGNOSTIC)
 * @param sampleRate sample rate in [0.0, 1.0]; used only when mode is SAMPLED
 */
public record RuntimeCaptureConfig(CaptureMode captureMode, double sampleRate) {

  private static final double DEFAULT_SAMPLE_RATE = 1.0;

  /**
   * Creates a config with the given mode and default sample rate (1.0).
   *
   * @param captureMode the capture mode
   */
  public RuntimeCaptureConfig(CaptureMode captureMode) {
    this(captureMode, DEFAULT_SAMPLE_RATE);
  }

  /**
   * Creates a config with the given mode and sample rate.
   *
   * @param captureMode the capture mode
   * @param sampleRate sample rate in [0.0, 1.0]; used only when mode is SAMPLED
   */
  public RuntimeCaptureConfig {
    if (captureMode == null) {
      throw new IllegalArgumentException("captureMode must not be null");
    }
    if (sampleRate < 0.0 || sampleRate > 1.0) {
      throw new IllegalArgumentException("sampleRate must be in [0.0, 1.0], got: " + sampleRate);
    }
  }

  /**
   * Returns whether any capture is enabled.
   *
   * @return true if mode is SAMPLED or DIAGNOSTIC
   */
  public boolean isEnabled() {
    return captureMode != CaptureMode.OFF;
  }

  /**
   * Determines whether a given sample should be captured when in SAMPLED mode.
   *
   * <p>Uses a deterministic proportion algorithm: over N samples, approximately {@code sampleRate *
   * N} are captured. For sample index i, capture when {@code floor((i+1)*sampleRate) >
   * floor(i*sampleRate)}.
   *
   * @param sampleIndex a monotonically increasing sample index (e.g. event count)
   * @return true if this sample should be captured
   */
  public boolean shouldCapture(long sampleIndex) {
    if (captureMode == CaptureMode.OFF) {
      return false;
    }
    if (captureMode == CaptureMode.DIAGNOSTIC) {
      return true;
    }
    if (sampleRate >= 1.0) {
      return true;
    }
    if (sampleRate <= 0.0) {
      return false;
    }
    return Math.floor((sampleIndex + 1) * sampleRate) > Math.floor(sampleIndex * sampleRate);
  }
}
