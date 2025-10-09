# D&D Game Coordinator Agent

A D&D combat coordinator that demonstrates A2A (Agent-to-Agent) protocol by orchestrating multiple character agents in turn-based battles. This agent is written using Quarkus LangChain4j and makes use of the [A2A Java](https://github.com/a2aproject/a2a-java) SDK.

## Purpose

This agent demonstrates A2A protocol capabilities by:
- **Calling other agents** via A2A protocol (warrior, wizard, druid, enemy)
- **Coordinating turn-based combat** between multiple independent agents
- **Managing combat state** across distributed agents
- **Providing combat narration** for the battle encounter

## Prerequisites

- Java 17 or higher
- Maven 3.9+
- Google Gemini API Key
- **All character agents must be running**:
  - Warrior agent on port 10003
  - Wizard agent on port 10004
  - Druid agent on port 10005
  - Enemy agent on port 10006
  - Dice Roll agent on port 10007

## Running the Coordinator

1. Navigate to the `game_coordinator` directory:

    ```bash
    cd agents/game_coordinator
    ```

2. Create a .env file:

   ```bash
   cp .env.example .env
   ```

   Update the `.env` file with your Google AI Studio API Key:

   ```bash
   QUARKUS_LANGCHAIN4J_AI_GEMINI_API_KEY=your_api_key_here
   ```

3. **Start all other agents first** (see their respective READMEs):
   ```bash
   # Terminal 1 - Warrior
   cd agents/warrior && mvn quarkus:dev

   # Terminal 2 - Wizard
   cd agents/wizard && mvn quarkus:dev

   # Terminal 3 - Druid
   cd agents/druid && mvn quarkus:dev

   # Terminal 4 - Enemy
   cd agents/enemy && mvn quarkus:dev

   # Terminal 5 - Dice Roll
   cd agents/dice_roll && mvn quarkus:dev
   ```

4. Run the Game Coordinator Agent:

   **NOTE:** By default, the agent will start on port 10008.

   ```bash
   mvn quarkus:dev
   ```

5. In a separate terminal, connect using an A2A client:

    ```bash
    cd samples/python/hosts/cli
    uv run . --agent http://localhost:10008
    ```

## How It Works

### A2A Protocol Communication

The coordinator uses the A2A Java SDK to call other agents:

1. **Get agent card** from the target agent's URL
2. **Build A2A client** with JSON-RPC transport
3. **Create message** with combat instructions
4. **Send task** and collect response via event stream

Example from `GameCoordinatorService.java`:

```java
// Get agent card
AgentCard agentCard = new A2ACardResolver(agentUrl).getAgentCard();

// Build client
Client client = new ClientBuilder()
        .transport(new JSONRPCTransport(new JSONRPCTransportConfig(agentUrl)))
        .build();

// Create message
List<Part> parts = new ArrayList<>();
parts.add(new TextPart(messageText));
Message message = new Message("user", parts);

// Send task
client.runTask(agentCard, message, (event) -> {
    if (event instanceof MessageEvent msgEvent) {
        // Process response
    }
});
```

### Combat Flow

1. **Initialization**:
   - Warrior: 100 HP
   - Wizard: 100 HP
   - Druid: 100 HP
   - Enemy: 250 HP

2. **Turn Loop** (max 20 turns):
   - **Enemy Turn**: Coordinator calls enemy agent (port 10006)
     - Enemy chooses mode (warrior/wizard/hybrid based on HP)
     - Enemy executes action
     - Damage applied to player character
   - **Player Turn**: Coordinator selects player character
     - Calls warrior, wizard, or druid agent
     - Character executes action
     - Damage applied to enemy

3. **Victory Condition**: Enemy HP ≤ 0 (party wins) or all players HP ≤ 0 (party loses)

## Example Interaction

### Input
```
"A Goblin Warlord (HP: 200) emerges from the dungeon! Your heroes must defend the village!"
```

### Combat Output

```markdown
⚔️ **COMBAT BEGINS!**

**Dungeon Master**: A Goblin Warlord (HP: 200) emerges from the dungeon! Your heroes must defend the village!

---
### Turn 1 - Enemy Turn
[Enemy agent response]
*Enemy deals 30 damage to warrior!*

### Turn 1 - Player Turn
**Warrior**: [Warrior agent response]
*Warrior deals 40 damage to enemy!*

---
### Turn 2 - Enemy Turn
...

---
## **COMBAT ENDED!**
🎉 **VICTORY!** The party has defeated the enemy!

**Final Status:**
- Warrior: 70 HP
- Wizard: 100 HP
- Druid: 100 HP
- Enemy: 0 HP
```

## Agent Configuration

Configured in `application.properties`:

```properties
# Agent addresses (A2A endpoints)
a2a.agents.warrior=http://localhost:10003
a2a.agents.wizard=http://localhost:10004
a2a.agents.druid=http://localhost:10005
a2a.agents.enemy=http://localhost:10006
a2a.agents.dice-roll=http://localhost:10007
```

## Architecture

### Components

**GameCoordinatorService**: Core coordination logic using A2A client
- Manages combat state (HP tracking)
- Calls character agents via A2A protocol
- Orchestrates turn-based flow

**GameCoordinatorAgent**: LangChain4j AI service (currently minimal)
- Could be enhanced for smarter tactical decisions

**GameCoordinatorAgentExecutorProducer**: A2A executor
- Processes incoming tasks
- Delegates to GameCoordinatorService

**GameCoordinatorAgentCardProducer**: A2A agent card
- Exposes "Coordinate Combat" skill
- Defines agent capabilities

### State Management

Simple HashMap-based HP tracking:

```java
Map<String, Integer> characterHP = new HashMap<>();
characterHP.put("warrior", 100);
characterHP.put("wizard", 100);
characterHP.put("druid", 100);
characterHP.put("enemy", 250);
```

Combat log built as StringBuilder for narrative output.

## A2A Protocol Demonstration

This agent showcases:

1. **Agent Discovery**: Using `A2ACardResolver` to fetch agent cards
2. **Client Building**: Creating A2A clients with JSON-RPC transport
3. **Message Passing**: Sending text messages between agents
4. **Event Handling**: Processing `MessageEvent` responses
5. **Multi-Agent Coordination**: Orchestrating 5 independent agents in a single workflow

## Limitations (By Design)

This is a **demonstration** of A2A protocol, not a full game:
- Simplified damage calculation (fixed values)
- Basic character selection (first alive)
- No complex state persistence
- No security validation
- No error recovery strategies
- No testing infrastructure

For a production system, you would add:
- Structured response parsing (JSON)
- Proper error handling and retries
- State persistence (database)
- Security validation of agent responses
- Comprehensive testing

## Example Use Cases

### Scenario 1: Quick Battle
```
Input: "A lone goblin attacks!"
Result: 3-turn battle, warrior defeats enemy quickly
```

### Scenario 2: Boss Fight
```
Input: "Dragon Lord (HP: 300) challenges your heroes!"
Result: 15-turn epic battle, multiple character rotations
```

### Scenario 3: Strategic Combat
```
Input: "Powerful wizard enemy casts devastating spells!"
Result: Coordinator adapts, uses druid healing, wizard counter-attacks
```

## Troubleshooting

**"Error calling agent"**: Ensure all 5 required agents are running on their respective ports

**"No response"**: Check agent logs for errors, verify API keys are set

**"Combat never ends"**: 20-turn limit prevents infinite loops, check character/enemy HP values

## Future Enhancements

Potential improvements for advanced A2A demonstration:
- Structured response parsing (JSON artifacts)
- Parallel agent calls for performance
- Agent capability negotiation
- Dynamic agent discovery
- Error recovery and retry logic
- Session state persistence
- Real dice roll integration (dice_roll agent)

## Disclaimer

This sample code is for **demonstration purposes** and illustrates the mechanics of the Agent-to-Agent (A2A) protocol. It showcases multi-agent coordination patterns but is not designed for production use.
