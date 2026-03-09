package net.szumigaj.persistencelens.core.scenario;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

@DisplayName("ScenarioContext")
class ScenarioContextTest {

  private static final String SCENARIO_ID = "scenario-1";
  private static final String SCENARIO_NAME = "Test scenario";
  private static final String ID_VALIDATION_MESSAGE = "id must not be null or blank";
  private static final String SAMPLE_ID_1 = "id1";
  private static final String SAMPLE_ID_2 = "id2";
  private static final String SAMPLE_NAME_1 = "name1";
  private static final String SAMPLE_NAME_2 = "name2";

  @Nested
  @DisplayName("construction")
  class Construction {

    @Test
    void shouldSetNameToNullWhenConstructedWithIdOnly() {
      // WHEN
      ScenarioContext ctx = new ScenarioContext(SCENARIO_ID);

      // THEN
      assertThat(ctx.id()).isEqualTo(SCENARIO_ID);
      assertThat(ctx.name()).isNull();
    }

    @Test
    void shouldPreserveIdAndNameWhenConstructedWithBoth() {
      // WHEN
      ScenarioContext ctx = new ScenarioContext(SCENARIO_ID, SCENARIO_NAME);

      // THEN
      assertThat(ctx.id()).isEqualTo(SCENARIO_ID);
      assertThat(ctx.name()).isEqualTo(SCENARIO_NAME);
    }

    @Test
    void shouldAllowNullNameWhenConstructedWithNullName() {
      // WHEN
      ScenarioContext ctx = new ScenarioContext(SCENARIO_ID, null);

      // THEN
      assertThat(ctx.id()).isEqualTo(SCENARIO_ID);
      assertThat(ctx.name()).isNull();
    }
  }

  @Nested
  @DisplayName("validation")
  class Validation {

    @Test
    void shouldThrowIllegalArgumentExceptionWhenIdIsNull() {
      // WHEN / THEN
      assertThatThrownBy(() -> new ScenarioContext(null))
          .isInstanceOf(IllegalArgumentException.class)
          .hasMessageContaining(ID_VALIDATION_MESSAGE);
    }

    @Test
    void shouldThrowIllegalArgumentExceptionWhenIdIsEmpty() {
      // WHEN / THEN
      assertThatThrownBy(() -> new ScenarioContext(""))
          .isInstanceOf(IllegalArgumentException.class)
          .hasMessageContaining(ID_VALIDATION_MESSAGE);
    }

    @Test
    void shouldThrowIllegalArgumentExceptionWhenIdIsBlank() {
      // WHEN / THEN
      assertThatThrownBy(() -> new ScenarioContext("   "))
          .isInstanceOf(IllegalArgumentException.class)
          .hasMessageContaining(ID_VALIDATION_MESSAGE);
    }

    @Test
    void shouldThrowIllegalArgumentExceptionWhenIdIsNullInTwoArgConstructor() {
      // WHEN / THEN
      assertThatThrownBy(() -> new ScenarioContext(null, SAMPLE_NAME_1))
          .isInstanceOf(IllegalArgumentException.class)
          .hasMessageContaining(ID_VALIDATION_MESSAGE);
    }
  }

  @Nested
  @DisplayName("equality and hashCode")
  class Equality {

    @Test
    void shouldBeEqualWhenContextsHaveSameIdAndName() {
      // GIVEN
      ScenarioContext a = new ScenarioContext(SAMPLE_ID_1, SAMPLE_NAME_1);
      ScenarioContext b = new ScenarioContext(SAMPLE_ID_1, SAMPLE_NAME_1);

      // WHEN / THEN
      assertThat(a).isEqualTo(b).hasSameHashCodeAs(b.hashCode());
    }

    @Test
    void shouldNotBeEqualWhenIdsDiffer() {
      // GIVEN
      ScenarioContext a = new ScenarioContext(SAMPLE_ID_1, SAMPLE_NAME_1);
      ScenarioContext b = new ScenarioContext(SAMPLE_ID_2, SAMPLE_NAME_1);

      // WHEN / THEN
      assertThat(a).isNotEqualTo(b);
    }

    @Test
    void shouldNotBeEqualWhenNamesDiffer() {
      // GIVEN
      ScenarioContext a = new ScenarioContext(SAMPLE_ID_1, SAMPLE_NAME_1);
      ScenarioContext b = new ScenarioContext(SAMPLE_ID_1, SAMPLE_NAME_2);

      // WHEN / THEN
      assertThat(a).isNotEqualTo(b);
    }

    @Test
    void shouldNotBeEqualToNullWhenCompared() {
      // GIVEN
      ScenarioContext ctx = new ScenarioContext(SAMPLE_ID_1);

      // WHEN / THEN
      assertThat(ctx).isNotEqualTo(null);
    }

    @Test
    void shouldNotBeEqualToUnrelatedTypeWhenCompared() {
      // GIVEN
      ScenarioContext ctx = new ScenarioContext(SAMPLE_ID_1);

      // WHEN / THEN
      assertThat(ctx).isNotEqualTo(SAMPLE_ID_1);
    }
  }
}
