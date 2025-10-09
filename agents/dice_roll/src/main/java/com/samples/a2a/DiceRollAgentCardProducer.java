package com.samples.a2a;

import io.a2a.server.PublicAgentCard;
import io.a2a.spec.AgentCapabilities;
import io.a2a.spec.AgentCard;
import io.a2a.spec.AgentSkill;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;
import jakarta.inject.Inject;
import java.util.Collections;
import org.eclipse.microprofile.config.inject.ConfigProperty;

/**
 * Producer for dice roll agent card configuration.
 * This class is final and not designed for extension.
 */
@ApplicationScoped
public final class DiceRollAgentCardProducer {

  /** The HTTP port for the agent service. */
  @Inject
  @ConfigProperty(name = "quarkus.http.port")
  private int httpPort;

  /**
   * Gets the HTTP port.
   *
   * @return the HTTP port
   */
  public int getHttpPort() {
    return httpPort;
  }

  /**
   * Produces the agent card for the dice roll agent.
   *
   * @return the configured agent card
   */
  @Produces
  @PublicAgentCard
  public AgentCard agentCard() {
    return new AgentCard.Builder()
        .name("D20 Dice Roller")
        .description("Certified random dice roller (1-20) with cryptographic verification. No LLM - pure dice rolling.")
        .url("http://localhost:" + getHttpPort())
        .version("1.0.0")
        .capabilities(
            new AgentCapabilities.Builder()
                .streaming(false)
                .pushNotifications(false)
                .stateTransitionHistory(false)
                .build())
        .defaultInputModes(Collections.singletonList("text"))
        .defaultOutputModes(Collections.singletonList("text"))
        .skills(
            Collections.singletonList(
                new AgentSkill.Builder()
                    .id("roll_dice")
                    .name("Roll D20 Dice")
                    .description(
                        "Roll a 20-sided dice (d20) and certify the result. "
                        + "Generates random number 1-20, creates timestamp, "
                        + "calculates SHA-256 hashcode, and stores certification. "
                        + "Returns: dice value, timestamp, hashcode, certification ID. "
                        + "No LLM involved - instant response.")
                    .tags(Collections.singletonList("dice"))
                    .examples(Collections.singletonList("Roll the dice"))
                    .build()))
        .protocolVersion("0.3.0")
        .build();
  }
}
