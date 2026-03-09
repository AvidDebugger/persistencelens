package net.szumigaj.persistencelens.spring.boot.autoconfigure;

import net.szumigaj.persistencelens.analysis.detector.NPlusOneDetector;
import net.szumigaj.persistencelens.capture.normalize.SqlNormalizer;
import net.szumigaj.persistencelens.capture.publish.InMemorySqlEventPublisher;
import net.szumigaj.persistencelens.capture.publish.SqlEventPublisher;
import net.szumigaj.persistencelens.core.config.RuntimeCaptureConfig;
import net.szumigaj.persistencelens.spring.boot.config.PersistenceLensProperties;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

/**
 * Auto-configuration for PersistenceLens.
 *
 * <p>Registers normalizer, publisher, detector, and runtime config when enabled via {@code
 * persistence-lens.enabled=true}.
 */
@AutoConfiguration
@ConditionalOnProperty(
    name = "persistence-lens.enabled",
    havingValue = "true",
    matchIfMissing = true)
@EnableConfigurationProperties(PersistenceLensProperties.class)
public class PersistenceLensAutoConfiguration {

  @Bean
  @ConditionalOnMissingBean
  public SqlNormalizer sqlNormalizer() {
    return new SqlNormalizer();
  }

  @Bean
  @ConditionalOnMissingBean(SqlEventPublisher.class)
  public InMemorySqlEventPublisher sqlEventPublisher() {
    return new InMemorySqlEventPublisher();
  }

  @Bean
  @ConditionalOnMissingBean
  public NPlusOneDetector nPlusOneDetector() {
    return new NPlusOneDetector();
  }

  @Bean
  @ConditionalOnMissingBean
  public RuntimeCaptureConfig runtimeCaptureConfig(PersistenceLensProperties properties) {
    return new RuntimeCaptureConfig(properties.getCaptureMode(), properties.getSampleRate());
  }
}
