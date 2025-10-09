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
 * Producer for warrior agent executor.
 * This class is final and not designed for extension.
 */
@ApplicationScoped
public final class WarriorAgentExecutorProducer {

    /**
     * The warrior agent instance.
     */
    @Inject
    private WarriorAgent warriorAgent;

    /**
     * Gets the warrior agent.
     *
     * @return the warrior agent
     */
    public WarriorAgent getWarriorAgent() {
        return warriorAgent;
    }

    /**
     * Produces the agent executor for the warrior agent.
     *
     * @return the configured agent executor
     */
    @Produces
    public AgentExecutor agentExecutor() {
        return new WarriorAgentExecutor(getWarriorAgent());
    }

    /**
     * Warrior agent executor implementation.
     */
    private static class WarriorAgentExecutor implements AgentExecutor {

        /**
         * The warrior agent instance.
         */
        private final WarriorAgent agent;

        /**
         * Constructor for WarriorAgentExecutor.
         *
         * @param warriorAgentInstance the warrior agent instance
         */
        WarriorAgentExecutor(final WarriorAgent warriorAgentInstance) {
            this.agent = warriorAgentInstance;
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

            // call the warrior agent with the user's message
            final String response = agent.chat(userMessage);

            // Check if the response indicates we need dice roll input
            // The LLM should indicate this in its response
            if (requiresDiceRoll(response)) {
                // Add the agent's strategy explanation as an artifact
                final TextPart strategyPart = new TextPart(response, null);
                updater.addArtifact(List.of(strategyPart), null, null, null);

                // Request input for the dice roll
                updater.requiresInput();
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
         * Determines if the agent's response indicates it needs a dice roll.
         * This is a heuristic check - in a real implementation, you might want
         * the LLM to output structured data or use a specific marker.
         *
         * @param response the agent's response
         * @return true if a dice roll is needed
         */
        private boolean requiresDiceRoll(final String response) {
            // Simple heuristic: check if the response asks for a dice roll
            final String lowerResponse = response.toLowerCase();
            return lowerResponse.contains("dice roll")
                || lowerResponse.contains("roll the dice")
                || lowerResponse.contains("roll a")
                || lowerResponse.contains("need your dice")
                || lowerResponse.contains("throw the dice");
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
