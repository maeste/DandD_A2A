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
 * Producer for enemy agent card configuration.
 * This class is final and not designed for extension.
 */
@ApplicationScoped
public final class EnemyAgentCardProducer {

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
   * Produces the agent card for the enemy agent.
   *
   * @return the configured agent card
   */
  @Produces
  @PublicAgentCard
  public AgentCard agentCard() {
    return new AgentCard.Builder()
        .name("D&D Enemy")
        .description("Powerful multi-class enemy with 250 HP. Adaptive combat tactics: aggressive when healthy (>100 HP), strategic when wounded (≤100 HP)")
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
                // Skill 1: Warrior Mode
                new AgentSkill.Builder()
                    .id("warrior_mode")
                    .name("Warrior Mode")
                    .description(
                        "Engage in melee combat using sword and shield. User specifies "
                        + "warrior mode, enemy chooses tactics based on health: "
                        + "Aggressive (>100 HP) prefers two-handed sword for maximum damage. "
                        + "Strategic (≤100 HP) balances one-handed+shield for defense. "
                        + "Single action per turn with health-aware tactical selection.")
                    .tags(Arrays.asList("combat", "melee", "sword", "shield", "warrior"))
                    .examples(
                        Arrays.asList(
                            "Use warrior mode",
                            "Attack with sword",
                            "Engage in melee combat"))
                    .build(),

                // Skill 2: Wizard Mode
                new AgentSkill.Builder()
                    .id("wizard_mode")
                    .name("Wizard Mode")
                    .description(
                        "Cast arcane spells for offense or defense. User specifies "
                        + "wizard mode, enemy selects spell based on health: "
                        + "Aggressive (>100 HP) prefers Chaos Bolt for massive damage "
                        + "despite self-damage. Strategic (≤100 HP) avoids Chaos Bolt, "
                        + "uses Arcane Missile or Shield Barrier. Single spell per turn.")
                    .tags(Arrays.asList("combat", "magic", "spells", "wizard", "arcane"))
                    .examples(
                        Arrays.asList(
                            "Use wizard mode",
                            "Cast a spell",
                            "Attack with magic"))
                    .build(),

                // Skill 3: Hybrid Mode
                new AgentSkill.Builder()
                    .id("hybrid_mode")
                    .name("Hybrid Mode (Dual-Class)")
                    .description(
                        "Execute TWO actions per turn: one warrior move and one wizard spell. "
                        + "User specifies hybrid mode, enemy chooses both actions strategically. "
                        + "Aggressive (>100 HP): Double offensive assault (two-handed sword + Chaos Bolt). "
                        + "Strategic (≤100 HP): Balanced approach (shield defense + safe spell). "
                        + "Requires TWO dice rolls. Most powerful but complex mode.")
                    .tags(Arrays.asList("combat", "hybrid", "multi-class", "dual-action", "advanced"))
                    .examples(
                        Arrays.asList(
                            "Use hybrid mode",
                            "Fight with both sword and magic",
                            "Execute dual-class assault"))
                    .build(),

                // Skill 4: Enemy Assessment
                new AgentSkill.Builder()
                    .id("enemy_assessment")
                    .name("Enemy Assessment")
                    .description(
                        "Display enemy capabilities, current tactical state, and health. "
                        + "Shows all three combat modes with current stance (Aggressive vs Strategic). "
                        + "Lists available warrior tools (sword/shield) and wizard spells. "
                        + "Reports current health out of 250 HP and explains tactical adaptations.")
                    .tags(Arrays.asList("status", "assessment", "capabilities", "health", "tactics"))
                    .examples(
                        Arrays.asList(
                            "Show your capabilities",
                            "What can you do?",
                            "Check enemy status and health"))
                    .build()))
        .protocolVersion("0.3.0")
        .build();
  }
}
