package net.szumigaj.persistencelens.spring.boot.config;

import static org.assertj.core.api.Assertions.assertThat;

import net.szumigaj.persistencelens.core.CaptureMode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

@DisplayName("PersistenceLensProperties")
class PersistenceLensPropertiesTest {

  @Nested
  @DisplayName("defaults")
  class Defaults {

    @Test
    void shouldHaveEnabledDiagnosticAndFullSampleRateWhenCreated() {
      // WHEN
      PersistenceLensProperties props = new PersistenceLensProperties();

      // THEN
      assertThat(props.isEnabled()).isTrue();
      assertThat(props.getCaptureMode()).isEqualTo(CaptureMode.DIAGNOSTIC);
      assertThat(props.getSampleRate()).isEqualTo(1.0);
    }
  }

  @Nested
  @DisplayName("property binding")
  class PropertyBinding {

    @Test
    void shouldReflectEnabledWhenSet() {
      // GIVEN
      PersistenceLensProperties props = new PersistenceLensProperties();

      // WHEN
      props.setEnabled(false);

      // THEN
      assertThat(props.isEnabled()).isFalse();
    }

    @Test
    void shouldReflectCaptureModeWhenSet() {
      // GIVEN
      PersistenceLensProperties props = new PersistenceLensProperties();

      // WHEN
      props.setCaptureMode(CaptureMode.SAMPLED);

      // THEN
      assertThat(props.getCaptureMode()).isEqualTo(CaptureMode.SAMPLED);
    }

    @Test
    void shouldReflectSampleRateWhenSet() {
      // GIVEN
      PersistenceLensProperties props = new PersistenceLensProperties();

      // WHEN
      props.setSampleRate(0.25);

      // THEN
      assertThat(props.getSampleRate()).isEqualTo(0.25);
    }
  }
}
