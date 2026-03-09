package net.szumigaj.persistencelens.capture;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import net.szumigaj.persistencelens.scenario.ScenarioContext;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

@DisplayName("InMemorySqlEventPublisher")
class InMemorySqlEventPublisherTest {

  private InMemorySqlEventPublisher publisher = new InMemorySqlEventPublisher();
  private final ScenarioContext context = new ScenarioContext("scenario-1");

  @Nested
  @DisplayName("publish")
  class Publish {

    @Test
    void storesNonNullEvents() {
      SqlExecutionEvent e = usersByIdEvent(0);
      publisher.publish(e);
      assertThat(publisher.getEvents()).containsExactly(e);
      assertThat(publisher.size()).isEqualTo(1);
    }

    @Test
    void publishNullIsIgnored() {
      publisher.publish(null);
      assertThat(publisher.size()).isZero();
      assertThat(publisher.getEvents()).isEmpty();
    }

    @Test
    void multiplePublishesPreserveOrder() {
      SqlExecutionEvent e0 = usersByIdEvent(0);
      SqlExecutionEvent e1 = usersByIdEvent(1);
      SqlExecutionEvent e2 = usersByIdEvent(2);
      publisher.publish(e0);
      publisher.publish(e1);
      publisher.publish(e2);
      assertThat(publisher.getEvents()).containsExactly(e0, e1, e2);
    }
  }

  @Nested
  @DisplayName("size")
  class Size {

    @Test
    void tracksPublishedCount() {
      assertThat(publisher.size()).isZero();
      publisher.publish(usersByIdEvent(0));
      assertThat(publisher.size()).isEqualTo(1);
      publisher.publish(usersByIdEvent(1));
      assertThat(publisher.size()).isEqualTo(2);
    }
  }

  @Nested
  @DisplayName("clear")
  class Clear {

    @Test
    void emptiesTheStore() {
      publisher.publish(usersByIdEvent(0));
      publisher.publish(usersByIdEvent(1));
      publisher.clear();
      assertThat(publisher.size()).isZero();
      assertThat(publisher.getEvents()).isEmpty();
    }

    @Test
    void clearOnEmptyPublisherIsNoOp() {
      publisher.clear();
      assertThat(publisher.size()).isZero();
    }
  }

  @Nested
  @DisplayName("getEvents")
  class GetEvents {

    @Test
    void returnsInsertionOrderSnapshot() {
      SqlExecutionEvent e0 = usersByIdEvent(0);
      SqlExecutionEvent e1 = usersByIdEvent(1);
      publisher.publish(e0);
      publisher.publish(e1);
      List<SqlExecutionEvent> events = publisher.getEvents();
      assertThat(events).containsExactly(e0, e1);
    }

    @Test
    void returnedListIsUnmodifiable() {
      publisher.publish(usersByIdEvent(0));
      List<SqlExecutionEvent> events = publisher.getEvents();
      assertThatThrownBy(() -> events.add(usersByIdEvent(1)))
          .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void returnedListIsDefensiveCopyNotLiveView() {
      publisher.publish(usersByIdEvent(0));
      List<SqlExecutionEvent> first = publisher.getEvents();
      publisher.publish(usersByIdEvent(1));
      List<SqlExecutionEvent> second = publisher.getEvents();
      assertThat(first).hasSize(1);
      assertThat(second).hasSize(2);
    }
  }

  private SqlExecutionEvent usersByIdEvent(long sequenceIndex) {
    String normalizedSql = "SELECT * FROM users WHERE id = ?";
    return new SqlExecutionEvent(
        "SELECT * FROM users WHERE id = 1",
        normalizedSql,
        SqlFingerprint.of(normalizedSql),
        context,
        0,
        sequenceIndex);
  }
}
