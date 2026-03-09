package net.szumigaj.persistencelens.core.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import net.szumigaj.persistencelens.core.CaptureMode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

@DisplayName("RuntimeCaptureConfig")
class RuntimeCaptureConfigTest {

  private static RuntimeCaptureConfig captureOff() {
    return new RuntimeCaptureConfig(CaptureMode.OFF);
  }

  private static RuntimeCaptureConfig sampled(double rate) {
    return new RuntimeCaptureConfig(CaptureMode.SAMPLED, rate);
  }

  private static RuntimeCaptureConfig sampled() {
    return new RuntimeCaptureConfig(CaptureMode.SAMPLED);
  }

  private static RuntimeCaptureConfig diagnostic() {
    return new RuntimeCaptureConfig(CaptureMode.DIAGNOSTIC);
  }

  @Nested
  @DisplayName("constructor - validation")
  class ConstructorValidation {

    @Test
    void shouldThrowIllegalArgumentExceptionWhenCaptureModeIsNull() {
      // WHEN / THEN
      assertThatThrownBy(() -> new RuntimeCaptureConfig(null))
          .isInstanceOf(IllegalArgumentException.class)
          .hasMessageContaining("captureMode");
    }

    @Test
    void shouldThrowIllegalArgumentExceptionWhenSampleRateIsBelowZero() {
      // WHEN / THEN
      assertThatThrownBy(() -> new RuntimeCaptureConfig(CaptureMode.SAMPLED, -0.1))
          .isInstanceOf(IllegalArgumentException.class)
          .hasMessageContaining("sampleRate");
    }

    @Test
    void shouldThrowIllegalArgumentExceptionWhenSampleRateIsAboveOne() {
      // WHEN / THEN
      assertThatThrownBy(() -> new RuntimeCaptureConfig(CaptureMode.SAMPLED, 1.1))
          .isInstanceOf(IllegalArgumentException.class)
          .hasMessageContaining("sampleRate");
    }

    @Test
    void shouldUseDefaultSampleRateWhenConstructedWithModeOnly() {
      // GIVEN
      RuntimeCaptureConfig config = sampled();

      // WHEN / THEN
      assertThat(config.sampleRate()).isEqualTo(1.0);
    }
  }

  @Nested
  @DisplayName("isEnabled")
  class IsEnabled {

    @Test
    void shouldReportDisabledWhenModeIsOff() {
      // GIVEN
      RuntimeCaptureConfig config = captureOff();

      // WHEN / THEN
      assertThat(config.isEnabled()).isFalse();
    }

    @Test
    void shouldReportEnabledWhenModeIsSampled() {
      // GIVEN
      RuntimeCaptureConfig config = sampled();

      // WHEN / THEN
      assertThat(config.isEnabled()).isTrue();
    }

    @Test
    void shouldReportEnabledWhenModeIsDiagnostic() {
      // GIVEN
      RuntimeCaptureConfig config = diagnostic();

      // WHEN / THEN
      assertThat(config.isEnabled()).isTrue();
    }
  }

  @Nested
  @DisplayName("shouldCapture - when OFF")
  class ShouldCaptureWhenOff {

    @Test
    void shouldNeverCaptureWhenModeIsOff() {
      // GIVEN
      RuntimeCaptureConfig config = captureOff();

      // WHEN / THEN
      assertThat(config.shouldCapture(0)).isFalse();
      assertThat(config.shouldCapture(100)).isFalse();
    }
  }

  @Nested
  @DisplayName("shouldCapture - when SAMPLED")
  class ShouldCaptureWhenSampled {

    @Test
    void shouldCaptureAllSamplesWhenSampleRateIsOne() {
      // GIVEN
      RuntimeCaptureConfig config = sampled(1.0);

      // WHEN / THEN
      assertThat(config.shouldCapture(0)).isTrue();
      assertThat(config.shouldCapture(1)).isTrue();
      assertThat(config.shouldCapture(99)).isTrue();
    }

    @Test
    void shouldCaptureNoSamplesWhenSampleRateIsZero() {
      // GIVEN
      RuntimeCaptureConfig config = sampled(0.0);

      // WHEN / THEN
      assertThat(config.shouldCapture(0)).isFalse();
      assertThat(config.shouldCapture(100)).isFalse();
    }

    @Test
    void shouldCaptureApproximatelyHalfWhenSampleRateIsHalf() {
      // GIVEN - proportion algorithm: capture when floor((i+1)*0.5) > floor(i*0.5)
      RuntimeCaptureConfig config = sampled(0.5);

      // WHEN / THEN - captures at indices 1, 3, 5, 7, 9 (50% of 10)
      assertThat(config.shouldCapture(0)).isFalse();
      assertThat(config.shouldCapture(1)).isTrue();
      assertThat(config.shouldCapture(2)).isFalse();
      assertThat(config.shouldCapture(3)).isTrue();
      assertThat(config.shouldCapture(4)).isFalse();
      assertThat(config.shouldCapture(5)).isTrue();
    }

    @Test
    void shouldCaptureApproximatelyQuarterWhenSampleRateIsQuarter() {
      // GIVEN - proportion algorithm: capture when floor((i+1)*0.25) > floor(i*0.25)
      RuntimeCaptureConfig config = sampled(0.25);

      // WHEN / THEN - captures at indices 3, 7, 11, 15 (25% of N)
      assertThat(config.shouldCapture(0)).isFalse();
      assertThat(config.shouldCapture(1)).isFalse();
      assertThat(config.shouldCapture(2)).isFalse();
      assertThat(config.shouldCapture(3)).isTrue();
      assertThat(config.shouldCapture(4)).isFalse();
      assertThat(config.shouldCapture(7)).isTrue();
      assertThat(config.shouldCapture(8)).isFalse();
    }

    @Test
    void shouldCaptureApproximatelyOneThirdWhenSampleRateIsApproximatelyOneThird() {
      // GIVEN - proportion algorithm: 0.34 yields ~34% over long run
      RuntimeCaptureConfig config = sampled(0.34);

      // WHEN / THEN - captures at 2, 5, 8, 11, ... (not every 3rd from 0)
      assertThat(config.shouldCapture(0)).isFalse();
      assertThat(config.shouldCapture(1)).isFalse();
      assertThat(config.shouldCapture(2)).isTrue();
      assertThat(config.shouldCapture(3)).isFalse();
      assertThat(config.shouldCapture(4)).isFalse();
      assertThat(config.shouldCapture(5)).isTrue();
      assertThat(config.shouldCapture(6)).isFalse();
      assertThat(config.shouldCapture(8)).isTrue();
    }

    @Test
    void shouldProduceDeterministicProportionWhenSamplingAtHalfRate() {
      // GIVEN
      RuntimeCaptureConfig config = sampled(0.5);

      // WHEN
      boolean[] captured = new boolean[10];
      for (int i = 0; i < 10; i++) {
        captured[i] = config.shouldCapture(i);
      }

      // THEN - proportion algorithm: false,true,false,true,false,true,false,true,false,true
      assertThat(captured)
          .containsExactly(false, true, false, true, false, true, false, true, false, true);
    }

    @Test
    void shouldAchieveCorrectProportionOverLargeSampleRange() {
      // GIVEN
      RuntimeCaptureConfig config = sampled(0.34);

      // WHEN
      int captured = 0;
      for (long i = 0; i < 1000; i++) {
        if (config.shouldCapture(i)) {
          captured++;
        }
      }

      // THEN - approximately 34% of 1000 = 340
      assertThat(captured).isBetween(330, 350);
    }
  }

  @Nested
  @DisplayName("shouldCapture - when DIAGNOSTIC")
  class ShouldCaptureWhenDiagnostic {

    @Test
    void shouldAlwaysCaptureWhenModeIsDiagnostic() {
      // GIVEN
      RuntimeCaptureConfig config = diagnostic();

      // WHEN / THEN
      assertThat(config.shouldCapture(0)).isTrue();
      assertThat(config.shouldCapture(1)).isTrue();
      assertThat(config.shouldCapture(100)).isTrue();
    }
  }
}
