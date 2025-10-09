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
 * Producer for druid agent card configuration.
 * This class is final and not designed for extension.
 */
@ApplicationScoped
public final class DruidAgentCardProducer {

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
   * Produces the agent card for the druid agent.
   *
   * @return the configured agent card
   */
  @Produces
  @PublicAgentCard
  public AgentCard agentCard() {
    return new AgentCard.Builder()
        .name("D&D Druid")
        .description("Compassionate druid healer and nature guardian with support magic and staff combat")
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
                // Skill 1: Healing Support
                new AgentSkill.Builder()
                    .id("healing_support")
                    .name("Healing Support")
                    .description(
                        "Heal any character using nature magic. First heal each hour is "
                        + "free. Subsequent heals within the same hour cause self-damage "
                        + "equal to half the healing given. The druid will check cooldown "
                        + "status, analyze the healing need, and willingly sacrifice own "
                        + "health to help allies. Manages both target and druid health.")
                    .tags(Arrays.asList("healing", "support", "health", "cooldown", "sacrifice"))
                    .examples(
                        Arrays.asList(
                            "Heal the warrior for their wounds",
                            "Cast healing on wizard_main",
                            "I need healing on myself",
                            "Heal warrior_main even if it costs you health"))
                    .build(),

                // Skill 2: Nature's Strike
                new AgentSkill.Builder()
                    .id("natures_strike")
                    .name("Nature's Strike")
                    .description(
                        "Use staff for basic melee combat when necessary. The druid "
                        + "is reluctant to fight, preferring healing and peace, but "
                        + "will defend with staff when needed. Attack deals dice roll "
                        + "damage with no defensive capability. Tracks druid health.")
                    .tags(Arrays.asList("combat", "staff", "attack", "defense", "melee"))
                    .examples(
                        Arrays.asList(
                            "Attack the goblin with your staff",
                            "Fight the enemy threatening our allies",
                            "Defend yourself with your staff"))
                    .build(),

                // Skill 3: Support Assessment
                new AgentSkill.Builder()
                    .id("support_assessment")
                    .name("Support Assessment")
                    .description(
                        "Display healing and combat capabilities with current status. "
                        + "Shows healing spell mechanics including cooldown timer and "
                        + "self-damage costs. Lists staff combat stats. Reports current "
                        + "druid health and explains role as healer and supporter.")
                    .tags(Arrays.asList("assessment", "capabilities", "status", "health", "cooldown"))
                    .examples(
                        Arrays.asList(
                            "Show me your healing abilities",
                            "What can you do?",
                            "Check your health and cooldown status",
                            "List your support capabilities"))
                    .build()))
        .protocolVersion("0.3.0")
        .build();
  }
}
