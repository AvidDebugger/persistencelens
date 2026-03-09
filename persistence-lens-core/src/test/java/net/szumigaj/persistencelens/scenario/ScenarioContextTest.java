package net.szumigaj.persistencelens.scenario;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

@DisplayName("ScenarioContext")
class ScenarioContextTest {

  @Nested
  @DisplayName("construction")
  class Construction {

    @Test
    void singleArgConstructorSetsNameToNull() {
      ScenarioContext ctx = new ScenarioContext("scenario-1");
      assertThat(ctx.id()).isEqualTo("scenario-1");
      assertThat(ctx.name()).isNull();
    }

    @Test
    void twoArgConstructorPreservesIdAndName() {
      ScenarioContext ctx = new ScenarioContext("scenario-1", "Test scenario");
      assertThat(ctx.id()).isEqualTo("scenario-1");
      assertThat(ctx.name()).isEqualTo("Test scenario");
    }

    @Test
    void twoArgConstructorAllowsNullName() {
      ScenarioContext ctx = new ScenarioContext("scenario-1", null);
      assertThat(ctx.id()).isEqualTo("scenario-1");
      assertThat(ctx.name()).isNull();
    }
  }

  @Nested
  @DisplayName("validation")
  class Validation {

    @Test
    void rejectsNullId() {
      assertThatThrownBy(() -> new ScenarioContext(null))
          .isInstanceOf(IllegalArgumentException.class)
          .hasMessageContaining("id must not be null or blank");
    }

    @Test
    void rejectsEmptyId() {
      assertThatThrownBy(() -> new ScenarioContext(""))
          .isInstanceOf(IllegalArgumentException.class)
          .hasMessageContaining("id must not be null or blank");
    }

    @Test
    void rejectsBlankId() {
      assertThatThrownBy(() -> new ScenarioContext("   "))
          .isInstanceOf(IllegalArgumentException.class)
          .hasMessageContaining("id must not be null or blank");
    }

    @Test
    void rejectsNullIdInTwoArgConstructor() {
      assertThatThrownBy(() -> new ScenarioContext(null, "name"))
          .isInstanceOf(IllegalArgumentException.class)
          .hasMessageContaining("id must not be null or blank");
    }
  }

  @Nested
  @DisplayName("equality and hashCode")
  class Equality {

    @Test
    void equalContextsAreEqual() {
      ScenarioContext a = new ScenarioContext("id", "name");
      ScenarioContext b = new ScenarioContext("id", "name");
      assertThat(a).isEqualTo(b);
      assertThat(a.hashCode()).isEqualTo(b.hashCode());
    }

    @Test
    void differentIdsProduceDifferentContexts() {
      ScenarioContext a = new ScenarioContext("id1", "name");
      ScenarioContext b = new ScenarioContext("id2", "name");
      assertThat(a).isNotEqualTo(b);
    }

    @Test
    void differentNamesProduceDifferentContexts() {
      ScenarioContext a = new ScenarioContext("id", "name1");
      ScenarioContext b = new ScenarioContext("id", "name2");
      assertThat(a).isNotEqualTo(b);
    }

    @Test
    void notEqualToNull() {
      ScenarioContext ctx = new ScenarioContext("id");
      assertThat(ctx).isNotEqualTo(null);
    }

    @Test
    void notEqualToUnrelatedType() {
      ScenarioContext ctx = new ScenarioContext("id");
      assertThat(ctx).isNotEqualTo("id");
    }
  }
}
