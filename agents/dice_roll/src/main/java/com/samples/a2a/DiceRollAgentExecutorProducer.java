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
 * Producer for dice roll agent executor.
 * This class is final and not designed for extension.
 */
@ApplicationScoped
public final class DiceRollAgentExecutorProducer {

    /**
     * The dice roll service instance.
     */
    @Inject
    private DiceRollService diceRollService;

    /**
     * The certifier client for calling MCP server.
     */
    @Inject
    private CertifierClient certifierClient;

    /**
     * Gets the dice roll service.
     *
     * @return the dice roll service
     */
    public DiceRollService getDiceRollService() {
        return diceRollService;
    }

    /**
     * Gets the certifier client.
     *
     * @return the certifier client
     */
    public CertifierClient getCertifierClient() {
        return certifierClient;
    }

    /**
     * Produces the agent executor for the dice roll agent.
     *
     * @return the configured agent executor
     */
    @Produces
    public AgentExecutor agentExecutor() {
        return new DiceRollAgentExecutor(getDiceRollService(), getCertifierClient());
    }

    /**
     * Dice roll agent executor implementation.
     * No LLM involved - direct execution.
     */
    private static class DiceRollAgentExecutor implements AgentExecutor {

        /**
         * The dice roll service instance.
         */
        private final DiceRollService diceRollService;

        /**
         * The certifier client instance.
         */
        private final CertifierClient certifierClient;

        /**
         * Constructor for DiceRollAgentExecutor.
         *
         * @param diceRollServiceInstance the dice roll service instance
         * @param certifierClientInstance the certifier client instance
         */
        DiceRollAgentExecutor(final DiceRollService diceRollServiceInstance,
                              final CertifierClient certifierClientInstance) {
            this.diceRollService = diceRollServiceInstance;
            this.certifierClient = certifierClientInstance;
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

            // Roll the dice (no LLM needed)
            final int diceValue = diceRollService.rollD20();

            // Certify the dice roll via MCP
            final CertificationResult certResult = certifierClient.certifyDiceRoll(diceValue);

            // Format response
            final String response = formatDiceRollResponse(certResult);

            // Create response part and complete task
            final TextPart responsePart = new TextPart(response, null);
            final List<Part<?>> parts = List.of(responsePart);

            // Add the response as an artifact and complete the task
            updater.addArtifact(parts, null, null, null);
            updater.complete();
        }

        /**
         * Format the dice roll response.
         *
         * @param certResult the certification result
         * @return formatted response string
         */
        private String formatDiceRollResponse(final CertificationResult certResult) {
            return String.format("""
                🎲 **Dice Roll Result**

                **Value**: %d
                **Timestamp**: %s
                **Hashcode**: %s
                **Certification ID**: %s

                ✅ Roll certified and verified
                """,
                certResult.getDiceValue(),
                certResult.getTimestamp(),
                certResult.getHashcode(),
                certResult.getCertificationId());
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
