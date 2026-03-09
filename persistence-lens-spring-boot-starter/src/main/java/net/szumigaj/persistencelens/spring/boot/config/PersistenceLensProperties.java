package net.szumigaj.persistencelens.spring.boot.config;

import net.szumigaj.persistencelens.core.CaptureMode;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuration properties for PersistenceLens.
 *
 * <p>Supports enabling/disabling via {@code persistence-lens.enabled}, capture mode, and sample
 * rate.
 */
@ConfigurationProperties(prefix = "persistence-lens")
public class PersistenceLensProperties {

  /** Whether PersistenceLens is enabled. Default: true. */
  private boolean enabled = true;

  /** Capture mode. Default: DIAGNOSTIC. */
  private CaptureMode captureMode = CaptureMode.DIAGNOSTIC;

  /** Sample rate in [0.0, 1.0] when capture mode is SAMPLED. Default: 1.0. */
  private double sampleRate = 1.0;

  public boolean isEnabled() {
    return enabled;
  }

  public void setEnabled(boolean enabled) {
    this.enabled = enabled;
  }

  public CaptureMode getCaptureMode() {
    return captureMode;
  }

  public void setCaptureMode(CaptureMode captureMode) {
    this.captureMode = captureMode;
  }

  public double getSampleRate() {
    return sampleRate;
  }

  public void setSampleRate(double sampleRate) {
    this.sampleRate = sampleRate;
  }
}
