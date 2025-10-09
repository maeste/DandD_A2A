# Game Coordinator Implementation Guide

## A2A Client Event Handling (Beta2 SDK)

### Event Types Available

```java
// Beta2 SDK has these event types:
ClientEvent (interface)
├── MessageEvent - contains Message from agent
├── TaskEvent - contains Task
└── TaskUpdateEvent - contains Task + UpdateEvent
```

### Key Classes

```java
// Task structure
Task {
    TaskStatus getStatus()
    List<Artifact> getArtifacts()
    List<Message> getHistory()
}

// TaskStatus structure (Record)
TaskStatus {
    TaskState state()      // SUBMITTED, WORKING, INPUT_REQUIRED, COMPLETED, etc.
    Message message()      // Optional message from agent
    OffsetDateTime timestamp()
}

// TaskState constants
TaskState.SUBMITTED
TaskState.WORKING
TaskState.INPUT_REQUIRED  // ← Agent needs input!
TaskState.COMPLETED
TaskState.CANCELED
TaskState.FAILED
```

### Client API Methods

```java
Client client = Client.builder(agentCard)
    .transport(new JSONRPCTransport(config))
    .build();

// Send message with event consumers
client.sendMessage(
    message,                           // Message to send
    List<BiConsumer<ClientEvent, AgentCard>> consumers,  // Event handlers
    Consumer<Throwable> errorHandler,  // Error handler
    callContext                        // Optional context
);

// Get task status
Task task = client.getTask(taskQueryParams, callContext);
```

## INPUT_REQUIRED Handling Flow

### Scenario: Warrior Agent Needs Dice Roll

```
1. GameCoordinator sends: "Fight enemy with 100 HP!"
   ↓
2. Warrior agent responds with:
   - TaskUpdateEvent
   - task.getStatus().state() == TaskState.INPUT_REQUIRED
   - Message: "I choose TWO-HANDED sword! Roll your dice!"
   ↓
3. GameCoordinator detects INPUT_REQUIRED:
   - Extract strategy message from task artifacts
   - Call dice_roll agent → get dice value
   ↓
4. GameCoordinator sends new message: "15" (dice roll value)
   ↓
5. Warrior agent completes:
   - TaskUpdateEvent
   - task.getStatus().state() == TaskState.COMPLETED
   - Message: "Attack: 90 damage, Defense: 90"
```

### Implementation Pattern

```java
public String callAgentWithDiceSupport(String agentUrl, String initialMessage) {
    // 1. Get agent card
    AgentCard agentCard = new A2ACardResolver(agentUrl).getAgentCard();

    // 2. Build client
    Client client = Client.builder(agentCard)
        .transport(new JSONRPCTransport(new JSONRPCTransportConfig(agentUrl)))
        .build();

    // 3. State tracking
    AtomicReference<String> finalResponse = new AtomicReference<>();
    AtomicReference<String> taskId = new AtomicReference<>();
    AtomicBoolean needsInput = new AtomicBoolean(false);

    // 4. Event consumer
    BiConsumer<ClientEvent, AgentCard> consumer = (event, card) -> {
        if (event instanceof TaskUpdateEvent taskUpdateEvent) {
            Task task = taskUpdateEvent.getTask();
            taskId.set(task.getId());

            TaskState state = task.getStatus().state();

            if (state == TaskState.INPUT_REQUIRED) {
                // Agent needs dice roll!
                needsInput.set(true);

                // Get strategy message from artifacts
                if (!task.getArtifacts().isEmpty()) {
                    Artifact artifact = task.getArtifacts().get(task.getArtifacts().size() - 1);
                    // Extract message from artifact
                }

            } else if (state == TaskState.COMPLETED) {
                // Agent finished!
                if (!task.getArtifacts().isEmpty()) {
                    Artifact artifact = task.getArtifacts().get(task.getArtifacts().size() - 1);
                    // Extract final response
                    finalResponse.set(extractText(artifact));
                }
            }
        }

        if (event instanceof MessageEvent messageEvent) {
            // Handle message events
        }
    };

    // 5. Send initial message
    Message initialMsg = createUserMessage(initialMessage);
    client.sendMessage(initialMsg, List.of(consumer), error -> {
        System.err.println("Error: " + error.getMessage());
    }, null);

    // 6. Wait for INPUT_REQUIRED
    waitFor(() -> needsInput.get() || finalResponse.get() != null);

    // 7. If input needed, get dice roll and send it
    if (needsInput.get()) {
        // Call dice agent
        int diceValue = callDiceAgent();

        // Send dice value as new message
        Message diceMsg = createUserMessage(String.valueOf(diceValue));
        client.sendMessage(diceMsg, List.of(consumer), error -> {}, null);

        // Wait for completion
        waitFor(() -> finalResponse.get() != null);
    }

    // 8. Return final response
    return finalResponse.get();
}
```

## GameCoordinatorService Redesign

### Current Issues
1. ❌ Uses `AtomicReference<String>` to collect response - doesn't handle multi-turn
2. ❌ No INPUT_REQUIRED detection
3. ❌ No dice roll coordination
4. ❌ Simple blocking wait doesn't work for stateful conversations

### Needed Changes

```java
@ApplicationScoped
public class GameCoordinatorService {

    @ConfigProperty(name = "a2a.agents.warrior")
    String warriorUrl;

    @ConfigProperty(name = "a2a.agents.dice-roll")
    String diceRollUrl;

    /**
     * Call an agent and handle INPUT_REQUIRED for dice rolls.
     */
    private String callAgentWithDiceSupport(String agentUrl, String initialMessage) {
        AgentCard agentCard = new A2ACardResolver(agentUrl).getAgentCard();
        Client client = Client.builder(agentCard)
            .transport(new JSONRPCTransport(new JSONRPCTransportConfig(agentUrl)))
            .build();

        // State for multi-turn conversation
        CompletableFuture<String> responseFuture = new CompletableFuture<>();
        AtomicBoolean waitingForInput = new AtomicBoolean(false);

        // Event consumer
        BiConsumer<ClientEvent, AgentCard> consumer = (event, card) -> {
            if (event instanceof TaskUpdateEvent taskUpdateEvent) {
                Task task = taskUpdateEvent.getTask();
                TaskState state = task.getStatus().state();

                if (state == TaskState.INPUT_REQUIRED) {
                    // Agent needs dice input
                    waitingForInput.set(true);

                    // Get dice roll from dice_roll agent
                    int diceValue = callDiceRollAgent();

                    // Send dice value back
                    try {
                        Message diceMsg = createUserMessage(String.valueOf(diceValue));
                        client.sendMessage(diceMsg, List.of(this::createConsumer),
                            error -> responseFuture.completeExceptionally(error), null);
                    } catch (Exception e) {
                        responseFuture.completeExceptionally(e);
                    }

                } else if (state == TaskState.COMPLETED) {
                    // Extract final response from artifacts
                    String response = extractResponseFromTask(task);
                    responseFuture.complete(response);
                }
            }
        };

        // Send initial message
        try {
            Message initialMsg = createUserMessage(initialMessage);
            client.sendMessage(initialMsg, List.of(consumer),
                error -> responseFuture.completeExceptionally(error), null);

            // Wait for completion (with timeout)
            return responseFuture.get(60, TimeUnit.SECONDS);

        } catch (Exception e) {
            return "Error: " + e.getMessage();
        } finally {
            client.close();
        }
    }

    /**
     * Call dice_roll agent to get a random d20 value.
     */
    private int callDiceRollAgent() {
        try {
            AgentCard diceCard = new A2ACardResolver(diceRollUrl).getAgentCard();
            Client diceClient = Client.builder(diceCard)
                .transport(new JSONRPCTransport(new JSONRPCTransportConfig(diceRollUrl)))
                .build();

            CompletableFuture<Integer> diceFuture = new CompletableFuture<>();

            BiConsumer<ClientEvent, AgentCard> diceConsumer = (event, card) -> {
                if (event instanceof TaskUpdateEvent taskUpdateEvent) {
                    Task task = taskUpdateEvent.getTask();
                    if (task.getStatus().state() == TaskState.COMPLETED) {
                        // Parse dice value from response
                        String response = extractResponseFromTask(task);
                        int value = parseDiceValue(response);
                        diceFuture.complete(value);
                    }
                }
            };

            Message msg = createUserMessage("Roll the dice");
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
            if (lastArtifact.getParts() != null) {
                StringBuilder text = new StringBuilder();
                for (Part<?> part : lastArtifact.getParts()) {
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
        // Response format: "🎲 **Dice Roll Result**\n**Value**: 14\n..."
        Pattern pattern = Pattern.compile("\\*\\*Value\\*\\*:\\s*(\\d+)");
        Matcher matcher = pattern.matcher(response);
        if (matcher.find()) {
            return Integer.parseInt(matcher.group(1));
        }
        return new java.util.Random().nextInt(20) + 1; // Fallback
    }

    /**
     * Create a user message.
     */
    private Message createUserMessage(String text) {
        List<Part> parts = List.of(new TextPart(text));
        return new Message("user", parts);
    }
}
```

## Complete Combat Flow

```
DM Input: "Goblin (150 HP) attacks!"
  ↓
GameCoordinator.coordinateCombat()
  ↓
TURN 1 - Enemy Turn:
  ├─ Call enemy agent: "Use warrior mode. HP: 250"
  ├─ Enemy: INPUT_REQUIRED "I choose two-handed! Roll dice!"
  ├─ Call dice_roll: → 14
  ├─ Send "14" to enemy
  ├─ Enemy: COMPLETED "Attack: 84 damage to warrior!"
  └─ Update warrior HP: 100 → 16
  ↓
TURN 2 - Player Turn:
  ├─ Call warrior agent: "Enemy HP: 166. Attack!"
  ├─ Warrior: INPUT_REQUIRED "Two-handed sword! Roll!"
  ├─ Call dice_roll: → 18
  ├─ Send "18" to warrior
  ├─ Warrior: COMPLETED "Attack: 108 damage!"
  └─ Update enemy HP: 166 → 58
  ↓
TURN 3 - Enemy Turn:
  ... continues until victory/defeat
```

## Key Takeaways

1. **TaskUpdateEvent** contains the Task with current state
2. **TaskState.INPUT_REQUIRED** signals agent needs more input
3. **client.sendMessage()** can be called multiple times for the same task
4. **CompletableFuture** is better than AtomicReference for async flow
5. **Dice coordination** happens inside the event consumer
6. **Close clients** after use to avoid resource leaks

## Next Steps

1. Update GameCoordinatorService with proper event handling
2. Implement callAgentWithDiceSupport() method
3. Implement callDiceRollAgent() method
4. Test with warrior agent (simplest case)
5. Extend to wizard, druid, enemy agents
6. Build full combat loop with turn alternation
