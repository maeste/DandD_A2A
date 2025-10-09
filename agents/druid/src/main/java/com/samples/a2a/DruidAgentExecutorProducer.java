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
 * Producer for druid agent executor.
 * This class is final and not designed for extension.
 */
@ApplicationScoped
public final class DruidAgentExecutorProducer {

    /**
     * The druid agent instance.
     */
    @Inject
    private DruidAgent druidAgent;

    /**
     * Gets the druid agent.
     *
     * @return the druid agent
     */
    public DruidAgent getDruidAgent() {
        return druidAgent;
    }

    /**
     * Produces the agent executor for the druid agent.
     *
     * @return the configured agent executor
     */
    @Produces
    public AgentExecutor agentExecutor() {
        return new DruidAgentExecutor(getDruidAgent());
    }

    /**
     * Druid agent executor implementation.
     */
    private static class DruidAgentExecutor implements AgentExecutor {

        /**
         * The druid agent instance.
         */
        private final DruidAgent agent;

        /**
         * Constructor for DruidAgentExecutor.
         *
         * @param druidAgentInstance the druid agent instance
         */
        DruidAgentExecutor(final DruidAgent druidAgentInstance) {
            this.agent = druidAgentInstance;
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

            // call the druid agent with the user's message
            final String response = agent.chat(userMessage);

            // Check if the response indicates we need dice roll input
            if (requiresDiceRoll(response)) {
                // Add the agent's explanation as an artifact
                final TextPart explanationPart = new TextPart(response, null);
                updater.addArtifact(List.of(explanationPart), null, null, null);

                // Request input for the dice roll
                //updater.requestInput("Please provide your dice roll result (1-20)");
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
                || lowerResponse.contains("need your dice")
                || lowerResponse.contains("throw the dice")
                || lowerResponse.contains("healing power")
                || lowerResponse.contains("cast the spell");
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
