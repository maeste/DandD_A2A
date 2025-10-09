package com.samples.a2a;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;
import jakarta.inject.Inject;
import java.util.List;

import io.a2a.server.agentexecution.AgentExecutor;
import io.a2a.server.agentexecution.RequestContext;
import io.a2a.server.events.EventQueue;
import io.a2a.server.tasks.TaskUpdater;
import io.a2a.spec.JSONRPCError;
import io.a2a.spec.Message;
import io.a2a.spec.Part;
import io.a2a.spec.Task;
import io.a2a.spec.TaskNotCancelableError;
import io.a2a.spec.TaskState;
import io.a2a.spec.TextPart;

/**
 * Producer for enemy agent executor with health-based tactical routing.
 * This class is final and not designed for extension.
 */
@ApplicationScoped
public final class EnemyAgentExecutorProducer {

    /**
     * The aggressive enemy agent instance (for health >100 HP).
     */
    @Inject
    private EnemyAgentAggressive aggressiveAgent;

    /**
     * The strategic enemy agent instance (for health ≤100 HP).
     */
    @Inject
    private EnemyAgentStrategic strategicAgent;

    /**
     * Gets the aggressive enemy agent.
     *
     * @return the aggressive enemy agent
     */
    public EnemyAgentAggressive getAggressiveAgent() {
        return aggressiveAgent;
    }

    /**
     * Gets the strategic enemy agent.
     *
     * @return the strategic enemy agent
     */
    public EnemyAgentStrategic getStrategicAgent() {
        return strategicAgent;
    }

    /**
     * Produces the agent executor for the enemy agent.
     *
     * @return the configured agent executor
     */
    @Produces
    public AgentExecutor agentExecutor() {
        return new EnemyAgentExecutor(getAggressiveAgent(), getStrategicAgent());
    }

    /**
     * Enemy agent executor implementation with health-based routing.
     */
    private static class EnemyAgentExecutor implements AgentExecutor {

        /**
         * The aggressive enemy agent instance.
         */
        private final EnemyAgentAggressive aggressiveAgent;

        /**
         * The strategic enemy agent instance.
         */
        private final EnemyAgentStrategic strategicAgent;

        /**
         * Health threshold for tactical switch.
         */
        private static final int STRATEGIC_THRESHOLD = 100;

        /**
         * Constructor for EnemyAgentExecutor.
         *
         * @param aggressiveAgentInstance the aggressive agent instance
         * @param strategicAgentInstance the strategic agent instance
         */
        EnemyAgentExecutor(final EnemyAgentAggressive aggressiveAgentInstance,
                           final EnemyAgentStrategic strategicAgentInstance) {
            this.aggressiveAgent = aggressiveAgentInstance;
            this.strategicAgent = strategicAgentInstance;
        }

        @Override
        public void execute(final RequestContext context,
                            final EventQueue eventQueue) throws JSONRPCError {
            final TaskUpdater updater = new TaskUpdater(context, eventQueue);

            // mark the task as submitted and start working on it
            if (context.getTask() == null) {
                updater.submit();
            }
            updater.startWork();

            // extract the text from the message
            final String userMessage = extractTextFromMessage(
                    context.getMessage());

            // Determine which agent to use based on enemy health
            // For simplicity, we check if message contains health info or assume need to check
            // In a real implementation, you'd query health_manager MCP here
            // For now, we'll route based on message content hints or default to aggressive

            // This is a simplified routing - in production you'd call health_manager
            // to get actual current HP before routing
            final String response = routeToAgent(userMessage);

            // Check if the response indicates we need dice roll input
            if (requiresDiceRoll(response)) {
                // Add the agent's explanation as an artifact
                final TextPart explanationPart = new TextPart(response, null);
                updater.addArtifact(List.of(explanationPart), null, null, null);

                // Check if hybrid mode needs TWO dice rolls
                if (isHybridMode(response)) {
                    //updater.requestInput("Please provide TWO dice rolls (first for warrior action, second for wizard action)");
                    updater.requiresInput();
                } else {
                    //updater.requestInput("Please provide your dice roll result (1-20)");
                    updater.requiresInput();
                }
            } else {
                // create the response part and complete the task
                final TextPart responsePart = new TextPart(response, null);
                final List<Part<?>> parts = List.of(responsePart);

                // add the response as an artifact and complete the task
                updater.addArtifact(parts, null, null, null);
                updater.complete();
            }
        }

        /**
         * Routes the request to appropriate agent based on health status.
         * In production, this would query health_manager to get actual HP.
         *
         * @param message the user message
         * @return the agent response
         */
        private String routeToAgent(final String message) {
            // SIMPLIFIED: In production, query health_manager MCP for actual HP
            // For now, we'll use message hints or default behavior

            // If message contains health indicator, route accordingly
            // Otherwise, start with aggressive (assuming high health initially)

            // This is where you'd call health_manager.get_health("enemy_main")
            // and check if current_health > STRATEGIC_THRESHOLD

            // For this implementation, we'll default to aggressive
            // The LLM agent itself will check health via MCP tools
            // But we route to the agent with the appropriate tactical mindset

            // Default to aggressive for initial combat
            // The agent will use health_manager tools to check actual HP
            return aggressiveAgent.chat(message);

            // In production implementation:
            // int currentHealth = queryHealthManager("enemy_main");
            // if (currentHealth > STRATEGIC_THRESHOLD) {
            //     return aggressiveAgent.chat(message);
            // } else {
            //     return strategicAgent.chat(message);
            // }
        }

        /**
         * Determines if the agent's response indicates it needs a dice roll.
         *
         * @param response the agent's response
         * @return true if a dice roll is needed
         */
        private boolean requiresDiceRoll(final String response) {
            final String lowerResponse = response.toLowerCase();
            return lowerResponse.contains("dice roll")
                || lowerResponse.contains("roll the dice")
                || lowerResponse.contains("roll a")
                || lowerResponse.contains("roll your")
                || lowerResponse.contains("roll two")
                || lowerResponse.contains("need your dice")
                || lowerResponse.contains("throw the dice");
        }

        /**
         * Determines if hybrid mode is being used (needs 2 dice rolls).
         *
         * @param response the agent's response
         * @return true if hybrid mode
         */
        private boolean isHybridMode(final String response) {
            final String lowerResponse = response.toLowerCase();
            return lowerResponse.contains("two actions")
                || lowerResponse.contains("two dice")
                || lowerResponse.contains("hybrid")
                || lowerResponse.contains("dual")
                || lowerResponse.contains("first for warrior")
                || lowerResponse.contains("action 1")
                || lowerResponse.contains("action 2");
        }

        private String extractTextFromMessage(final Message message) {
            final StringBuilder textBuilder = new StringBuilder();
            if (message.getParts() != null) {
                for (final Part part : message.getParts()) {
                    if (part instanceof TextPart textPart) {
                        textBuilder.append(textPart.getText());
                    }
                }
            }
            return textBuilder.toString();
        }

        @Override
        public void cancel(final RequestContext context,
                           final EventQueue eventQueue) throws JSONRPCError {
            final Task task = context.getTask();

            if (task.getStatus().state() == TaskState.CANCELED) {
                // task already cancelled
                throw new TaskNotCancelableError();
            }

            if (task.getStatus().state() == TaskState.COMPLETED) {
                // task already completed
                throw new TaskNotCancelableError();
            }

            // cancel the task
            final TaskUpdater updater = new TaskUpdater(context, eventQueue);
            updater.cancel();
        }
    }
}
