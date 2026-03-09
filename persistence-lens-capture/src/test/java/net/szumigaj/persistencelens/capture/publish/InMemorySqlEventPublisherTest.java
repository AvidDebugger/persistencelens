package net.szumigaj.persistencelens.capture.publish;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import net.szumigaj.persistencelens.core.model.SqlExecutionEvent;
import net.szumigaj.persistencelens.core.model.SqlFingerprint;
import net.szumigaj.persistencelens.core.scenario.ScenarioContext;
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
    void shouldStoreEventWhenEventIsPublished() {
      // GIVEN
      SqlExecutionEvent e = usersByIdEvent(0);

      // WHEN
      publisher.publish(e);

      // THEN
      assertThat(publisher.getEvents()).containsExactly(e);
      assertThat(publisher.size()).isEqualTo(1);
    }

    @Test
    void shouldIgnoreEventWhenNullIsPublished() {
      // WHEN
      publisher.publish(null);

      // THEN
      assertThat(publisher.size()).isZero();
      assertThat(publisher.getEvents()).isEmpty();
    }

    @Test
    void shouldReturnEventsInInsertionOrderWhenMultipleEventsPublished() {
      // GIVEN
      SqlExecutionEvent e0 = usersByIdEvent(0);
      SqlExecutionEvent e1 = usersByIdEvent(1);
      SqlExecutionEvent e2 = usersByIdEvent(2);

      // WHEN
      publisher.publish(e0);
      publisher.publish(e1);
      publisher.publish(e2);

      // THEN
      assertThat(publisher.getEvents()).containsExactly(e0, e1, e2);
    }
  }

  @Nested
  @DisplayName("size")
  class Size {

    @Test
    void shouldReturnSizeEqualToPublishedCountWhenEventsAdded() {
      // GIVEN / WHEN / THEN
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
    void shouldReturnEmptyWhenClearCalled() {
      // GIVEN
      publisher.publish(usersByIdEvent(0));
      publisher.publish(usersByIdEvent(1));

      // WHEN
      publisher.clear();

      // THEN
      assertThat(publisher.size()).isZero();
      assertThat(publisher.getEvents()).isEmpty();
    }

    @Test
    void shouldRemainEmptyWhenClearCalledOnEmptyPublisher() {
      // WHEN
      publisher.clear();

      // THEN
      assertThat(publisher.size()).isZero();
    }
  }

  @Nested
  @DisplayName("getEvents")
  class GetEvents {

    @Test
    void shouldReturnEventsInInsertionOrderWhenGetEventsCalled() {
      // GIVEN
      SqlExecutionEvent e0 = usersByIdEvent(0);
      SqlExecutionEvent e1 = usersByIdEvent(1);
      publisher.publish(e0);
      publisher.publish(e1);

      // WHEN
      List<SqlExecutionEvent> events = publisher.getEvents();

      // THEN
      assertThat(events).containsExactly(e0, e1);
    }

    @Test
    void shouldReturnUnmodifiableListWhenGetEventsCalled() {
      // GIVEN
      publisher.publish(usersByIdEvent(0));
      List<SqlExecutionEvent> events = publisher.getEvents();
      SqlExecutionEvent sampleEvent = usersByIdEvent(1);

      // WHEN / THEN
      assertThatThrownBy(() -> events.add(sampleEvent))
          .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void shouldReturnSnapshotNotLiveViewWhenGetEventsCalled() {
      // GIVEN
      publisher.publish(usersByIdEvent(0));
      List<SqlExecutionEvent> first = publisher.getEvents();

      // WHEN
      publisher.publish(usersByIdEvent(1));
      List<SqlExecutionEvent> second = publisher.getEvents();

      // THEN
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
