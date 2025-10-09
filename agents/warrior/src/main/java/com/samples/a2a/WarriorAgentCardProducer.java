package com.samples.a2a;

import io.a2a.server.PublicAgentCard;
import io.a2a.spec.AgentCapabilities;
import io.a2a.spec.AgentCard;
import io.a2a.spec.AgentSkill;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;
import jakarta.inject.Inject;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.eclipse.microprofile.config.inject.ConfigProperty;

/**
 * Producer for warrior agent card configuration.
 * This class is final and not designed for extension.
 */
@ApplicationScoped
public final class WarriorAgentCardProducer {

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
   * Produces the agent card for the warrior agent.
   *
   * @return the configured agent card
   */
  @Produces
  @PublicAgentCard
  public AgentCard agentCard() {
    return new AgentCard.Builder()
        .name("D&D Warrior")
        .description("Aggressive D&D warrior specialized in sword combat with tactical expertise")
        .url("http://localhost:" + getHttpPort())
        .version("1.0.0")
        .capabilities(
            new AgentCapabilities.Builder()
                .streaming(true)
                .pushNotifications(false)
                .stateTransitionHistory(false)
                .build())
        .defaultInputModes(Collections.singletonList("text"))
        .defaultOutputModes(Collections.singletonList("text"))
        .skills(
            Arrays.asList(
                // Skill 1: Combat Engagement
                new AgentSkill.Builder()
                    .id("combat_engagement")
                    .name("Combat Engagement")
                    .description(
                        "Engage in combat with an enemy. Provide enemy description with "
                        + "attack power and required damage to defeat. The warrior will "
                        + "analyze and choose the best combat strategy (one-handed with "
                        + "shield or two-handed sword), then request a dice roll to "
                        + "execute the attack and defense.")
                    .tags(Arrays.asList("combat", "attack", "defense", "strategy"))
                    .examples(
                        Arrays.asList(
                            "Fight a goblin with 15 attack power requiring 20 damage to kill",
                            "Combat an orc dealing 25 damage and needing 35 damage to defeat",
                            "Engage a dragon with 50 attack power that needs 100 damage"))
                    .build(),

                // Skill 2: Battle Strategy
                new AgentSkill.Builder()
                    .id("battle_strategy")
                    .name("Battle Strategy")
                    .description(
                        "Provide tactical combat advice and strategic recommendations. "
                        + "The warrior analyzes enemy capabilities and suggests the "
                        + "optimal approach without executing combat.")
                    .tags(Arrays.asList("strategy", "tactics", "advice", "planning"))
                    .examples(
                        Arrays.asList(
                            "What strategy should I use against a heavily armored knight?",
                            "Should I use shield or two-handed sword against fast enemies?",
                            "Give me combat advice for fighting multiple weak enemies"))
                    .build(),

                // Skill 3: Equipment Assessment
                new AgentSkill.Builder()
                    .id("equipment_assessment")
                    .name("Equipment Assessment")
                    .description(
                        "Assess and list available combat equipment with maximum "
                        + "attack and defense values. Shows capabilities for each "
                        + "equipment configuration (sword one-handed, sword two-handed, shield).")
                    .tags(Arrays.asList("equipment", "gear", "stats", "capabilities"))
                    .examples(
                        Arrays.asList(
                            "Show me your equipment",
                            "What gear do you have?",
                            "List your weapons and their stats"))
                    .build()))
        .protocolVersion("0.3.0")
        .build();
  }
}
