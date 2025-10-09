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
 * Producer for wizard agent card configuration.
 * This class is final and not designed for extension.
 */
@ApplicationScoped
public final class WizardAgentCardProducer {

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
   * Produces the agent card for the wizard agent.
   *
   * @return the configured agent card
   */
  @Produces
  @PublicAgentCard
  public AgentCard agentCard() {
    return new AgentCard.Builder()
        .name("D&D Wizard")
        .description("Strategic D&D wizard specialized in arcane magic with intelligent spell selection and health management")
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
                // Skill 1: Magical Combat
                new AgentSkill.Builder()
                    .id("magical_combat")
                    .name("Magical Combat")
                    .description(
                        "Engage enemies using arcane spells. Provide enemy stats "
                        + "(attack power and required damage). The wizard analyzes "
                        + "and chooses the optimal spell strategy: Shield Barrier "
                        + "(defensive), Arcane Missile (safe attack), or Chaos Bolt "
                        + "(high-risk/high-reward). Manages health, applies self-damage "
                        + "from risky spells, and requests dice rolls for execution.")
                    .tags(Arrays.asList("combat", "magic", "spells", "health", "strategy"))
                    .examples(
                        Arrays.asList(
                            "Fight a goblin with 15 attack power requiring 30 damage to kill",
                            "Combat a dragon with 50 attack requiring 150 damage to defeat",
                            "Engage an orc dealing 20 damage needing 40 damage to kill"))
                    .build(),

                // Skill 2: Spell Arsenal Assessment
                new AgentSkill.Builder()
                    .id("spell_arsenal_assessment")
                    .name("Spell Arsenal Assessment")
                    .description(
                        "Display complete spell inventory with detailed statistics "
                        + "including attack, defense, and self-damage values. Shows "
                        + "current wizard health status and explains tactical uses "
                        + "of each spell in the arsenal.")
                    .tags(Arrays.asList("spells", "abilities", "stats", "health", "inventory"))
                    .examples(
                        Arrays.asList(
                            "Show me your spells",
                            "What magic can you cast?",
                            "List your abilities and current health"))
                    .build(),

                // Skill 3: Tactical Spellcasting
                new AgentSkill.Builder()
                    .id("tactical_spellcasting")
                    .name("Tactical Spellcasting")
                    .description(
                        "Provide strategic advice on spell selection and combat tactics. "
                        + "Analyzes enemy capabilities, wizard's current health, and "
                        + "calculates risk vs reward for different spell choices. Offers "
                        + "scholarly recommendations for optimal combat strategies.")
                    .tags(Arrays.asList("strategy", "tactics", "advice", "analysis"))
                    .examples(
                        Arrays.asList(
                            "Should I use Chaos Bolt against a heavily armored enemy?",
                            "What's the best spell for fighting multiple weak enemies?",
                            "When should I use defensive magic vs offensive spells?",
                            "Give me strategic advice for low health situations"))
                    .build()))
        .protocolVersion("0.3.0")
        .build();
  }
}
