# D&D Druid Agent

A compassionate D&D druid agent specializing in healing support and nature-based combat. This agent is written using Quarkus LangChain4j and makes use of the [A2A Java](https://github.com/a2aproject/a2a-java) SDK.

## Features

The druid provides three core support skills with integrated health management:

### 1. Healing Support
Heal any character (allies or self) with cooldown-based resource management:
- **First heal per hour**: FREE (no self-damage)
- **Subsequent heals within same hour**: Causes self-damage = healing amount ÷ 2
- **Cooldown period**: 60 minutes from last use
- **Strategic trade-off**: Help allies frequently but at personal health cost

The druid checks cooldown status, analyzes healing needs, willingly accepts self-damage cost, and manages health for both healer and target.

### 2. Nature's Strike
Basic staff combat for defensive situations:
- **Attack**: 1×dice damage
- **Defense**: 0 (no defensive capability)
- **Philosophy**: Reluctant combatant, prefers healing over fighting
- Uses staff only when necessary

### 3. Support Assessment
View healing and combat capabilities with current status:
- Lists healing spell with cooldown timer and self-damage mechanics
- Shows staff combat stats
- Displays current druid health
- Explains role as healer and supporter

## Health System

- **Starting Health**: 100 HP
- **Character ID**: "druid_main"
- **Auto-initialized** at interaction start
- **Healing cost**: 0 HP (first use) or dice÷2 HP (within cooldown)
- **Defeated at**: 0 HP

## Cooldown Mechanics

### First Heal (Free)
```
Time: 0 minutes since last heal
Cost: 0 HP self-damage
Effect: Heals target for dice_roll HP
Cooldown: Starts 60-minute timer
```

### Overhealing (Costly)
```
Time: < 60 minutes since last heal
Cost: dice_roll ÷ 2 HP self-damage
Effect: Heals target for dice_roll HP
Cooldown: Resets 60-minute timer
```

### After Cooldown Expires
```
Time: ≥ 60 minutes since last heal
Cost: 0 HP self-damage (free again)
Effect: Heals target for dice_roll HP
Cooldown: Starts new 60-minute timer
```

## Prerequisites

- Java 17 or higher
- Python 3.13+ (for MCP servers)
- Google Gemini API Key
- `uv` Python package manager

## Running the Druid

1. Navigate to the `druid` directory:

    ```bash
    cd agents/druid
    ```

2. Create a .env file:

   ```bash
   cp .env.example .env
   ```

   Update with your Google AI Studio API Key:

   ```bash
   QUARKUS_LANGCHAIN4J_AI_GEMINI_API_KEY=your_api_key_here
   ```

3. Install the MCP servers:

   ```bash
   # Install Healing MCP
   cd ../healing_mcp/mcp
   pip install -e .

   # Install Staff MCP
   cd ../../staff_mcp/mcp
   pip install -e .

   # Install Health Manager (if not already installed)
   cd ../../health_manager_mcp/mcp
   pip install -e .

   cd ../../druid
   ```

4. Run the Druid Agent:

   **NOTE:** By default, the agent will start on port 10005.

   ```bash
   mvn quarkus:dev
   ```

5. Connect using an A2A client:

    ```bash
    cd samples/python/hosts/cli
    uv run . --agent http://localhost:10005
    ```

## Example Interactions

### First Healing (Free)
```
User: "Heal the warrior"

Druid: [Checks health: 100 HP]
       [Checks cooldown: Not on cooldown]
       "I will gladly heal the warrior. This is my first healing this hour,
       so nature's energy flows freely without cost to me.
       Roll the dice for healing power."

User: "10"

Druid: "Healed warrior_main for 10 HP. No self-damage taken.
        My health: 100/100 HP
        Warrior's health restored."
```

### Overhealing (Costly)
```
User: "Heal the wizard now"

Druid: [Checks cooldown: On cooldown]
       "I will heal the wizard, though it will cost me. Your ally's need
       is worth my sacrifice. The burden of frequent healing weighs upon me.
       Roll for healing power."

User: "12"

Druid: "Healed wizard_main for 12 HP.
        Self-damage taken: 6 HP (half of healing given).
        My health: 94/100 HP
        The cost was worth it to save our friend."
```

### Support Assessment
```
User: "Show me your capabilities"

Druid: [Checks health and cooldown]
       "Healing Spell: dice_roll HP to any character
        - Cooldown status: On cooldown (35 minutes until free heal)
        - Next use will cost me dice÷2 HP in self-damage

        Staff Strike: 1×dice attack, 0 defense
        - Basic melee combat, defensive use only

        Current health: 94/100 HP (94%)

        I am a healer first, combatant only when necessary."
```

### Combat (Reluctant)
```
User: "Attack the goblin with your staff"

Druid: "I prefer peace and healing, but I will defend if needed.
        Nature guides my staff against this threat.
        Roll the dice."

User: "7"

Druid: "Staff strike: 7 damage dealt.
        My health: 94/100 HP
        May this conflict end swiftly."
```

## Strategic Gameplay

**Healing Resource Management:**
- First heal every hour is free - save for critical moments
- Can spam heals but costs druid's health
- Trade-off: Party healing vs druid survival
- Monitor cooldown before making healing decisions

**Team Role:**
- Primary healer and support
- Sacrifices own health to sustain allies
- Weak in direct combat (low attack, no defense)
- Requires team protection

**Tactical Considerations:**
- Use free heal strategically on most-needed ally
- Accept self-damage cost in emergencies
- Avoid combat when possible
- Track cooldown timer for optimal healing timing

## MCP Servers

The druid uses three MCP servers:
- **Healing MCP** (`healing_mcp.py`): heal_other() with cooldown tracking
- **Staff MCP** (`staff_mcp.py`): staff_strike() basic attack
- **Health Manager** (`health_manager_mcp.py`): Health tracking for druid and all characters

## Personality

**Compassionate Healer:**
- Selfless and nurturing
- Willing to sacrifice for others
- Wise about resource management
- Calm and peaceful demeanor
- Reluctant to engage in violence
- Uses nature/healing terminology
- Acknowledges cost but accepts it to help allies

## Disclaimer

Important: The sample code provided is for demonstration purposes and illustrates the mechanics of the Agent-to-Agent (A2A) protocol. When building production applications, treat any agent operating outside your direct control as a potentially untrusted entity.

All data received from external agents should be validated and sanitized to prevent security vulnerabilities.
