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
import org.eclipse.microprofile.config.inject.ConfigProperty;

/**
 * Producer for game coordinator agent card configuration.
 */
@ApplicationScoped
public final class GameCoordinatorAgentCardProducer {

    @Inject
    @ConfigProperty(name = "quarkus.http.port")
    private int httpPort;

    public int getHttpPort() {
        return httpPort;
    }

    @Produces
    @PublicAgentCard
    public AgentCard agentCard() {
        return new AgentCard.Builder()
                .name("D&D Game Coordinator")
                .description("Coordinates D&D combat encounters using A2A protocol to orchestrate multiple character agents in turn-based battles")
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
                                new AgentSkill.Builder()
                                        .id("coordinate_combat")
                                        .name("Coordinate Combat")
                                        .description(
                                                "Coordinate a full D&D combat encounter. Provide the battle situation "
                                                + "from the Dungeon Master. The coordinator will orchestrate turn-based "
                                                + "combat between the enemy and player party (Warrior, Wizard, Druid) "
                                                + "using A2A protocol to call each agent. Returns a complete combat summary.")
                                        .tags(Arrays.asList("combat", "coordination", "A2A", "turn-based", "battle"))
                                        .examples(
                                                Arrays.asList(
                                                        "A Goblin Chief (HP: 150) attacks your party!",
                                                        "An Orc Warlord emerges! Your heroes must defend!",
                                                        "Battle begins against a powerful enemy wizard!"))
                                        .build()))
                .protocolVersion("0.3.0")
                .build();
    }
}
