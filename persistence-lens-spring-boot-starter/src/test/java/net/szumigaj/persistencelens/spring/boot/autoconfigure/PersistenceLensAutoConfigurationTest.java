package net.szumigaj.persistencelens.spring.boot.autoconfigure;

import static org.assertj.core.api.Assertions.assertThat;

import net.szumigaj.persistencelens.analysis.detector.NPlusOneDetector;
import net.szumigaj.persistencelens.capture.normalize.SqlNormalizer;
import net.szumigaj.persistencelens.capture.publish.SqlEventPublisher;
import net.szumigaj.persistencelens.core.config.RuntimeCaptureConfig;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

@DisplayName("PersistenceLensAutoConfiguration")
class PersistenceLensAutoConfigurationTest {

  private final ApplicationContextRunner contextRunner =
      new ApplicationContextRunner()
          .withConfiguration(AutoConfigurations.of(PersistenceLensAutoConfiguration.class));

  @Nested
  @DisplayName("when enabled")
  class WhenEnabled {

    @Test
    void shouldLoadAllBeansWhenEnabledByDefault() {
      // WHEN / THEN
      contextRunner.run(
          context -> {
            assertThat(context).hasSingleBean(SqlNormalizer.class);
            assertThat(context).hasSingleBean(SqlEventPublisher.class);
            assertThat(context).hasSingleBean(NPlusOneDetector.class);
            assertThat(context).hasSingleBean(RuntimeCaptureConfig.class);
          });
    }

    @Test
    void shouldLoadAllBeansWhenExplicitlyEnabled() {
      // WHEN / THEN
      contextRunner
          .withPropertyValues("persistence-lens.enabled=true")
          .run(
              context -> {
                assertThat(context).hasSingleBean(SqlNormalizer.class);
                assertThat(context).hasSingleBean(SqlEventPublisher.class);
                assertThat(context).hasSingleBean(NPlusOneDetector.class);
                assertThat(context).hasSingleBean(RuntimeCaptureConfig.class);
              });
    }

    @Test
    void shouldUseDefaultCaptureModeAndRateWhenNoPropertiesSet() {
      // WHEN / THEN
      contextRunner.run(
          context -> {
            RuntimeCaptureConfig config = context.getBean(RuntimeCaptureConfig.class);
            assertThat(config.isEnabled()).isTrue();
            assertThat(config.captureMode())
                .isEqualTo(net.szumigaj.persistencelens.core.CaptureMode.DIAGNOSTIC);
            assertThat(config.sampleRate()).isEqualTo(1.0);
          });
    }

    @Test
    void shouldBindCaptureModeAndSampleRateWhenPropertiesSet() {
      // WHEN / THEN
      contextRunner
          .withPropertyValues(
              "persistence-lens.capture-mode=SAMPLED", "persistence-lens.sample-rate=0.5")
          .run(
              context -> {
                RuntimeCaptureConfig config = context.getBean(RuntimeCaptureConfig.class);
                assertThat(config.captureMode())
                    .isEqualTo(net.szumigaj.persistencelens.core.CaptureMode.SAMPLED);
                assertThat(config.sampleRate()).isEqualTo(0.5);
              });
    }
  }

  @Nested
  @DisplayName("when disabled")
  class WhenDisabled {

    @Test
    void shouldNotLoadBeansWhenExplicitlyDisabled() {
      // WHEN / THEN
      contextRunner
          .withPropertyValues("persistence-lens.enabled=false")
          .run(
              context -> {
                assertThat(context).doesNotHaveBean(SqlNormalizer.class);
                assertThat(context).doesNotHaveBean(SqlEventPublisher.class);
                assertThat(context).doesNotHaveBean(NPlusOneDetector.class);
                assertThat(context).doesNotHaveBean(RuntimeCaptureConfig.class);
              });
    }
  }
}
