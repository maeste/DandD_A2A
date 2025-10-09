# D&D Warrior Agent

An aggressive D&D warrior agent specialized in sword combat with tactical expertise. This agent is written using Quarkus LangChain4j and makes use of the [A2A Java](https://github.com/a2aproject/a2a-java) SDK.

## Features

The warrior provides three core combat skills:

### 1. Combat Engagement
Engage enemies in combat with intelligent strategy selection. The warrior analyzes enemy stats (attack power and required damage) and chooses between:
- **One-handed sword + shield**: Defensive style (Attack: 3×dice, Defense: 5×dice via shield)
- **Two-handed sword**: Aggressive balanced style (Attack: 6×dice, Defense: 6×dice)

The warrior will explain its strategic choice, then request a dice roll to execute the combat and return attack/defense results.

### 2. Battle Strategy
Pure tactical advice without combat execution. Ask for strategic recommendations about enemy types, equipment choices, or combat scenarios.

### 3. Equipment Assessment
Lists all available equipment with maximum attack/defense values:
- Sword (one-handed): 3×max_dice attack, 3×max_dice defense
- Sword (two-handed): 6×max_dice attack, 6×max_dice defense
- Shield (one-handed only): 0 attack, 5×max_dice defense

## Prerequisites

- Java 17 or higher
- Python 3.13+ (for MCP servers)
- Google Gemini API Key
- `uv` Python package manager

## Running the Sample

1. Navigate to the `warrior` directory:

    ```bash
    cd agents/warrior
    ```

2. Create a .env file:

   ```bash
   cp .env.example .env
   ```

   Update the `.env` file with your Google AI Studio API Key:

   ```bash
   QUARKUS_LANGCHAIN4J_AI_GEMINI_API_KEY=your_api_key_here
   ```

3. Install the MCP servers:

   ```bash
   # Install Sword MCP
   cd ../sword_mcp/mcp
   pip install -e .

   # Install Shield MCP
   cd ../../shield_mcp/mcp
   pip install -e .

   cd ../../warrior
   ```

4. Run the Warrior Agent:

   **NOTE:** By default, the agent will start on port 10003. To override this, add `-Dquarkus.http.port=YOUR_PORT` at the end of the command.

   ```bash
   mvn quarkus:dev
   ```

5. In a separate terminal, connect using an A2A client:

    ```bash
    cd samples/python/hosts/cli
    uv run . --agent http://localhost:10003
    ```

## Example Interactions

### Combat Engagement
```
User: "Fight a goblin with 15 attack power requiring 20 damage to kill"

Warrior: [Analyzes enemy, chooses strategy, explains choice]
         "I'll use TWO-HANDED grip for maximum damage!
         This goblin is weak - crush it with overwhelming force!
         Roll your dice, warrior!"

User: "5"

Warrior: "Attack: 30 damage, Defense: 30"
```

### Battle Strategy
```
User: "Should I use shield or two-handed sword against fast enemies?"

Warrior: [Provides tactical advice without dice rolls]
```

### Equipment Assessment
```
User: "Show me your equipment"

Warrior: "Sword (one-handed): Attack 3×dice / Defense 3×dice
         Sword (two-handed): Attack 6×dice / Defense 6×dice
         Shield: Attack 0 / Defense 5×dice"
```

## Combat Mechanics

**Equipment Combinations:**
- One-handed sword only: 3×dice attack, 3×dice defense
- Two-handed sword: 6×dice attack, 6×dice defense
- One-handed sword + shield: 3×dice attack, 5×dice defense (optimal defense)

**Combat Flow:**
1. Describe enemy (attack power + required damage)
2. Warrior analyzes and selects strategy
3. Warrior requests dice roll
4. User provides dice result
5. Warrior calculates and reports attack/defense values

## MCP Servers

The warrior uses two MCP servers:
- **Sword MCP** (`sword_mcp.py`): Provides `attack()` and `defend()` tools
- **Shield MCP** (`shield_mcp.py`): Provides `block()` tool (one-handed only)

## Disclaimer

Important: The sample code provided is for demonstration purposes and illustrates the mechanics of the Agent-to-Agent (A2A) protocol. When building production applications, it is critical to treat any agent operating outside of your direct control as a potentially untrusted entity.

All data received from an external agent should be validated and sanitized to prevent security vulnerabilities.
