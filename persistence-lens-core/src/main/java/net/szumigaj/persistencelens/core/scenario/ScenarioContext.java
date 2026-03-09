package net.szumigaj.persistencelens.core.scenario;

/**
 * Immutable identifier for a logical execution scenario.
 *
 * <p>A scenario groups SQL executions that belong to the same logical operation, e.g. a request,
 * transaction, or test case.
 *
 * @param id unique identifier for the scenario
 * @param name human-readable name, optional
 */
public record ScenarioContext(String id, String name) {

  /** Creates a scenario context with the given id and null name. */
  public ScenarioContext(String id) {
    this(id, null);
  }

  /** Creates a scenario context. */
  public ScenarioContext {
    if (id == null || id.isBlank()) {
      throw new IllegalArgumentException("id must not be null or blank");
    }
  }
}
