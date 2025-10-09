# D&D Wizard Agent

A strategic D&D wizard agent specialized in arcane magic with intelligent spell selection and health management. This agent is written using Quarkus LangChain4j and makes use of the [A2A Java](https://github.com/a2aproject/a2a-java) SDK.

## Features

The wizard provides three core magical skills with integrated health management:

### 1. Magical Combat
Engage enemies using intelligent spell selection:
- **Shield Barrier**: Pure defense (2×dice), no attack
- **Arcane Missile**: Safe attack (3×dice), no self-damage
- **Chaos Bolt**: Risky power attack (10×dice attack, 1×dice self-damage ALWAYS applied)

The wizard analyzes enemy stats, checks current health, chooses optimal spell, requests dice roll, and executes with health tracking.

### 2. Spell Arsenal Assessment
View complete spell inventory with stats and current health:
- Lists all three spells with attack/defense/self-damage values
- Displays current wizard health status
- Explains tactical uses of each spell

### 3. Tactical Spellcasting
Strategic advice on spell selection:
- Analyzes enemy capabilities vs wizard health
- Calculates risk vs reward for Chaos Bolt
- Recommends optimal combat strategies
- Health-aware decision making

## Health System

- **Starting Health**: 100 HP
- **Character ID**: "wizard_main"
- **Auto-initialized** at combat start
- **Chaos Bolt cost**: 1×dice self-damage (MANDATORY every cast)
- **Defeated at**: 0 HP

## Prerequisites

- Java 17 or higher
- Python 3.13+ (for MCP servers)
- Google Gemini API Key
- `uv` Python package manager

## Running the Wizard

1. Navigate to the `wizard` directory:

    ```bash
    cd agents/wizard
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
   # Install Defensive Enchantment
   cd ../enchantment_defense_mcp/mcp
   pip install -e .

   # Install Safe Attack Enchantment
   cd ../../enchantment_safe_attack_mcp/mcp
   pip install -e .

   # Install Risky Attack Enchantment
   cd ../../enchantment_risky_attack_mcp/mcp
   pip install -e .

   # Install Health Manager
   cd ../../health_manager_mcp/mcp
   pip install -e .

   cd ../../wizard
   ```

4. Run the Wizard Agent:

   **NOTE:** By default, the agent will start on port 10004.

   ```bash
   mvn quarkus:dev
   ```

5. Connect using an A2A client:

    ```bash
    cd samples/python/hosts/cli
    uv run . --agent http://localhost:10004
    ```

## Example Interactions

### Magical Combat
```
User: "Fight a goblin with 15 attack power requiring 30 damage to kill"

Wizard: [Checks health: 100 HP]
        [Analyzes: 30 damage needed, low enemy threat]
        "I shall cast Arcane Missile - a safe, consistent approach.
        This goblin poses minimal threat, no need for risky magic.
        Roll your d20 for spell power!"

User: "8"

Wizard: "Arcane Missile: 24 damage dealt, 0 defense
         Current health: 100/100 HP"
```

### Risky Spell Usage
```
User: "Fight a dragon with 50 attack requiring 150 damage"

Wizard: [Checks health: 100 HP]
        "This dragon requires overwhelming force. I will cast CHAOS BOLT!
        The self-damage risk is acceptable given our need for maximum damage.
        Roll your d20!"

User: "12"

Wizard: "Chaos Bolt unleashed: 120 damage dealt, 0 defense
         Self-damage taken: 12 HP
         Current health: 88/100 HP"
```

### Spell Arsenal
```
User: "Show me your spells"

Wizard: "Shield Barrier: 0 attack / 2×dice defense / 0 self-damage
         Arcane Missile: 3×dice attack / 0 defense / 0 self-damage
         Chaos Bolt: 10×dice attack / 0 defense / 1×dice self-damage

         Current health: 88/100 HP (88%)"
```

### Tactical Advice
```
User: "Should I use Chaos Bolt if I'm low on health?"

Wizard: [Analyzes risk]
        "Negative. Below 20 HP, Chaos Bolt is extremely risky.
        The self-damage could prove fatal. I recommend Shield Barrier
        for defense or Arcane Missile for safe damage output..."
```

## Spell Mechanics

**Shield Barrier** (Defensive Enchantment)
- Defense: 2 × dice_throw
- Attack: 0
- Self-damage: 0
- Best for: Survival, defensive scenarios

**Arcane Missile** (Safe Attack Enchantment)
- Attack: 3 × dice_throw
- Defense: 0
- Self-damage: 0
- Best for: Consistent damage, safe approach

**Chaos Bolt** (Risky Attack Enchantment)
- Attack: 10 × dice_throw
- Defense: 0
- Self-damage: 1 × dice_throw (ALWAYS applied)
- Best for: High-damage needs, when health is sufficient

## MCP Servers

The wizard uses four MCP servers:
- **Enchantment Defense** (`enchantment_defense_mcp.py`): Shield Barrier spell
- **Enchantment Safe Attack** (`enchantment_safe_attack_mcp.py`): Arcane Missile spell
- **Enchantment Risky Attack** (`enchantment_risky_attack_mcp.py`): Chaos Bolt spell
- **Health Manager** (`health_manager_mcp.py`): Health tracking and damage application

## Combat Strategy

The wizard uses LLM intelligence to:
1. Check current health status
2. Analyze enemy stats (attack power, required damage)
3. Calculate risk vs reward
4. Choose optimal spell
5. Execute and apply damage (including self-damage for Chaos Bolt)
6. Report results with updated health

## Disclaimer

Important: The sample code provided is for demonstration purposes and illustrates the mechanics of the Agent-to-Agent (A2A) protocol. When building production applications, treat any agent operating outside your direct control as a potentially untrusted entity.

All data received from external agents should be validated and sanitized to prevent security vulnerabilities.
