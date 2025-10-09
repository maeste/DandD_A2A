package com.samples.a2a;

import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import io.a2a.A2A;
import io.a2a.client.Client;
import io.a2a.client.ClientEvent;
import io.a2a.client.TaskUpdateEvent;
import io.a2a.client.http.A2ACardResolver;
import io.a2a.client.transport.jsonrpc.JSONRPCTransport;
import io.a2a.client.transport.jsonrpc.JSONRPCTransportConfig;
import io.a2a.spec.AgentCard;
import io.a2a.spec.Artifact;
import io.a2a.spec.Message;
import io.a2a.spec.Part;
import io.a2a.spec.Task;
import io.a2a.spec.TaskState;
import io.a2a.spec.TextPart;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.BiConsumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Service for coordinating D&D combat using A2A protocol to call other agents.
 */
@ApplicationScoped
public class GameCoordinatorService {

    @ConfigProperty(name = "a2a.agents.warrior")
    String warriorUrl;

    @ConfigProperty(name = "a2a.agents.wizard")
    String wizardUrl;

    @ConfigProperty(name = "a2a.agents.druid")
    String druidUrl;

    @ConfigProperty(name = "a2a.agents.enemy")
    String enemyUrl;

    @ConfigProperty(name = "a2a.agents.dice-roll")
    String diceRollUrl;

    // Simple state tracking
    private Map<String, Integer> characterHP = new HashMap<>();
    private int turnNumber = 0;
    private StringBuilder combatLog = new StringBuilder();

    /**
     * Initialize combat with starting HP values.
     */
    public void initializeCombat() {
        characterHP.clear();
        characterHP.put("warrior", 100);
        characterHP.put("wizard", 100);
        characterHP.put("druid", 100);
        characterHP.put("enemy", 250);
        turnNumber = 0;
        combatLog = new StringBuilder();
        combatLog.append("⚔️ **COMBAT BEGINS!**\n\n");
    }

    /**
     * Coordinate a full combat encounter.
     *
     * @param situation The DM's battle description
     * @return Combat summary
     */
    public String coordinateCombat(String situation) {
        initializeCombat();
        combatLog.append("**Dungeon Master**: ").append(situation).append("\n\n");

        // Combat loop: alternate between enemy and player turns
        while (isCombatOngoing()) {
            turnNumber++;

            // Enemy Turn
            combatLog.append("---\n### Turn ").append(turnNumber).append(" - Enemy Turn\n");
            executeEnemyTurn();

            if (!isCombatOngoing()) break;

            // Player Turn
            combatLog.append("\n### Turn ").append(turnNumber).append(" - Player Turn\n");
            executePlayerTurn();
        }

        // Combat ended
        combatLog.append("\n---\n## **COMBAT ENDED!**\n");
        if (characterHP.get("enemy") <= 0) {
            combatLog.append("🎉 **VICTORY!** The party has defeated the enemy!\n");
        } else {
            combatLog.append("💀 **DEFEAT!** The party has been vanquished!\n");
        }

        combatLog.append("\n**Final Status:**\n");
        combatLog.append("- Warrior: ").append(characterHP.get("warrior")).append(" HP\n");
        combatLog.append("- Wizard: ").append(characterHP.get("wizard")).append(" HP\n");
        combatLog.append("- Druid: ").append(characterHP.get("druid")).append(" HP\n");
        combatLog.append("- Enemy: ").append(characterHP.get("enemy")).append(" HP\n");

        return combatLog.toString();
    }

    /**
     * Execute enemy turn by calling enemy agent.
     */
    private void executeEnemyTurn() {
        int enemyHP = characterHP.get("enemy");
        String mode = enemyHP > 100 ? "warrior" : "wizard"; // Simple mode selection

        String instruction = String.format("Use %s mode. Your HP: %d. Choose your action!", mode, enemyHP);
        String response = callAgentWithDiceSupport(enemyUrl, instruction);

        combatLog.append(response).append("\n");

        // Parse damage from response (simplified - just look for a target)
        // In real implementation, would parse structured response
        // For demo, assume enemy damages warrior for 20-40 HP
        int damage = 30;
        String target = "warrior";

        if (characterHP.get(target) > 0) {
            characterHP.put(target, characterHP.get(target) - damage);
            combatLog.append(String.format("*Enemy deals %d damage to %s!*\n", damage, target));
        }
    }

    /**
     * Execute player turn by selecting and calling a character agent.
     */
    private void executePlayerTurn() {
        // Simple character selection: pick first alive character
        String selectedChar = selectPlayerCharacter();

        if (selectedChar == null) {
            combatLog.append("*No characters remaining!*\n");
            return;
        }

        int enemyHP = characterHP.get("enemy");
        String instruction = String.format("Attack the enemy! Enemy HP: %d. Give it your all!", enemyHP);

        String response = callAgentWithDiceSupport(getAgentUrl(selectedChar), instruction);
        combatLog.append("**").append(capitalize(selectedChar)).append("**: ").append(response).append("\n");

        // For demo, assume character deals 30-50 damage to enemy
        int damage = 40;
        characterHP.put("enemy", characterHP.get("enemy") - damage);
        combatLog.append(String.format("*%s deals %d damage to enemy!*\n", capitalize(selectedChar), damage));
    }

    /**
     * Select a player character for this turn (first alive one).
     */
    private String selectPlayerCharacter() {
        if (characterHP.get("warrior") > 0) return "warrior";
        if (characterHP.get("wizard") > 0) return "wizard";
        if (characterHP.get("druid") > 0) return "druid";
        return null;
    }

    /**
     * Get agent URL for a character name.
     */
    private String getAgentUrl(String characterName) {
        return switch (characterName) {
            case "warrior" -> warriorUrl;
            case "wizard" -> wizardUrl;
            case "druid" -> druidUrl;
            default -> null;
        };
    }

    /**
     * Call an agent via A2A protocol with support for INPUT_REQUIRED (dice rolls).
     *
     * @param agentUrl Agent endpoint URL
     * @param messageText Message to send
     * @return Agent's response
     */
    private String callAgentWithDiceSupport(String agentUrl, String messageText) {
        try {
            AgentCard agentCard = new A2ACardResolver(agentUrl).getAgentCard();
            Client client = Client.builder(agentCard)
                .withTransport(JSONRPCTransport.class, new JSONRPCTransportConfig())
                .build();

            CompletableFuture<String> responseFuture = new CompletableFuture<>();

            BiConsumer<ClientEvent, AgentCard> consumer = createEventConsumer(client, responseFuture);

            Message initialMsg = A2A.toUserMessage(messageText);
            client.sendMessage(initialMsg, List.of(consumer),
                error -> responseFuture.completeExceptionally(error), null);

            return responseFuture.get(60, TimeUnit.SECONDS);

        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
    }

    /**
     * Create an event consumer that handles INPUT_REQUIRED and COMPLETED states.
     */
    private BiConsumer<ClientEvent, AgentCard> createEventConsumer(
            Client client, CompletableFuture<String> responseFuture) {

        return new BiConsumer<ClientEvent, AgentCard>() {
            @Override
            public void accept(ClientEvent event, AgentCard card) {
                if (event instanceof TaskUpdateEvent taskUpdateEvent) {
                    Task task = taskUpdateEvent.getTask();
                    TaskState state = task.getStatus().state();

                    if (state == TaskState.INPUT_REQUIRED) {
                        // Agent needs dice input
                        int diceValue = callDiceRollAgent();

                        // Send dice value back, reusing this same consumer
                        try {
                            Message diceMsg = A2A.toUserMessage(String.valueOf(diceValue));
                            client.sendMessage(diceMsg, List.of(this),
                                error -> responseFuture.completeExceptionally(error), null);
                        } catch (Exception e) {
                            responseFuture.completeExceptionally(e);
                        }

                    } else if (state == TaskState.COMPLETED) {
                        String response = extractResponseFromTask(task);
                        responseFuture.complete(response);
                    }
                }
            }
        };
    }

    /**
     * Call dice_roll agent to get a random d20 value.
     */
    private int callDiceRollAgent() {
        try {
            AgentCard diceCard = new A2ACardResolver(diceRollUrl).getAgentCard();
            Client diceClient = Client.builder(diceCard)
                .withTransport(JSONRPCTransport.class, new JSONRPCTransportConfig())
                .build();

            CompletableFuture<Integer> diceFuture = new CompletableFuture<>();

            BiConsumer<ClientEvent, AgentCard> diceConsumer = (event, card) -> {
                if (event instanceof TaskUpdateEvent taskUpdateEvent) {
                    Task task = taskUpdateEvent.getTask();
                    if (task.getStatus().state() == TaskState.COMPLETED) {
                        String response = extractResponseFromTask(task);
                        int value = parseDiceValue(response);
                        diceFuture.complete(value);
                    }
                }
            };

            Message msg = A2A.toUserMessage("Roll the dice");
            diceClient.sendMessage(msg, List.of(diceConsumer),
                error -> diceFuture.completeExceptionally(error), null);

            return diceFuture.get(10, TimeUnit.SECONDS);

        } catch (Exception e) {
            // Fallback: random value
            return new java.util.Random().nextInt(20) + 1;
        }
    }

    /**
     * Extract text response from Task artifacts.
     */
    private String extractResponseFromTask(Task task) {
        if (task.getArtifacts() != null && !task.getArtifacts().isEmpty()) {
            Artifact lastArtifact = task.getArtifacts().get(task.getArtifacts().size() - 1);
            if (lastArtifact.parts() != null) {
                StringBuilder text = new StringBuilder();
                for (Part<?> part : lastArtifact.parts()) {
                    if (part instanceof TextPart textPart) {
                        text.append(textPart.getText());
                    }
                }
                return text.toString();
            }
        }
        return "";
    }

    /**
     * Parse dice value from dice_roll agent response.
     */
    private int parseDiceValue(String response) {
        Pattern pattern = Pattern.compile("\\*\\*Value\\*\\*:\\s*(\\d+)");
        Matcher matcher = pattern.matcher(response);
        if (matcher.find()) {
            return Integer.parseInt(matcher.group(1));
        }
        return new java.util.Random().nextInt(20) + 1;
    }

    /**
     * Check if combat is still ongoing.
     */
    private boolean isCombatOngoing() {
        boolean enemyAlive = characterHP.get("enemy") > 0;
        boolean partyAlive = characterHP.get("warrior") > 0
                || characterHP.get("wizard") > 0
                || characterHP.get("druid") > 0;
        return enemyAlive && partyAlive && turnNumber < 20; // Max 20 turns for demo
    }

    /**
     * Capitalize first letter.
     */
    private String capitalize(String str) {
        if (str == null || str.isEmpty()) return str;
        return str.substring(0, 1).toUpperCase() + str.substring(1);
    }
}
