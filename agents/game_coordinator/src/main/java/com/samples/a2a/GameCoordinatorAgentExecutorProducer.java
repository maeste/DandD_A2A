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
 * Producer for game coordinator agent executor.
 */
@ApplicationScoped
public final class GameCoordinatorAgentExecutorProducer {

    @Inject
    private GameCoordinatorService coordinatorService;

    public GameCoordinatorService getCoordinatorService() {
        return coordinatorService;
    }

    @Produces
    public AgentExecutor agentExecutor() {
        return new GameCoordinatorAgentExecutor(getCoordinatorService());
    }

    /**
     * Game coordinator agent executor implementation.
     */
    private static class GameCoordinatorAgentExecutor implements AgentExecutor {

        private final GameCoordinatorService service;

        GameCoordinatorAgentExecutor(final GameCoordinatorService coordinatorService) {
            this.service = coordinatorService;
        }

        @Override
        public void execute(final RequestContext context,
                            final EventQueue eventQueue) throws JSONRPCError {
            final TaskUpdater updater = new TaskUpdater(context, eventQueue);

            // Mark the task as submitted and start working on it
            if (context.getTask() == null) {
                updater.submit();
            }
            updater.startWork();

            // Extract the DM situation from the message
            final String situation = extractTextFromMessage(context.getMessage());

            // Coordinate the combat encounter
            final String combatSummary = service.coordinateCombat(situation);

            // Create response part and complete task
            final TextPart responsePart = new TextPart(combatSummary, null);
            final List<Part<?>> parts = List.of(responsePart);

            // Add the response as an artifact and complete the task
            updater.addArtifact(parts, null, null, null);
            updater.complete();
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
                throw new TaskNotCancelableError();
            }

            if (task.getStatus().state() == TaskState.COMPLETED) {
                throw new TaskNotCancelableError();
            }

            final TaskUpdater updater = new TaskUpdater(context, eventQueue);
            updater.cancel();
        }
    }
}
