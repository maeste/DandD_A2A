# D&D Enemy Agent

A powerful multi-class enemy with adaptive combat tactics. Uses dual AI agents that switch based on health status. This agent is written using Quarkus LangChain4j and makes use of the [A2A Java](https://github.com/a2aproject/a2a-java) SDK.

## Features

The enemy provides multi-class combat with health-based tactical adaptation:

### Dual AI System
- **EnemyAgentAggressive** (Health >100 HP): Arrogant, offensive-focused tactics
- **EnemyAgentStrategic** (Health ≤100 HP): Cautious, balanced tactics
- **Automatic Routing**: Executor routes to appropriate AI based on current HP

### Combat Modes (User Selects)

#### 1. Warrior Mode
User specifies warrior mode, AI chooses tactics:
- **Aggressive (>100 HP)**: Two-handed sword (6×dice attack/defense)
- **Strategic (≤100 HP)**: One-handed+shield (3×dice attack, 5×dice defense)
- Single action per turn

#### 2. Wizard Mode
User specifies wizard mode, AI chooses spell:
- **Aggressive (>100 HP)**: Chaos Bolt (10×dice attack, 1×dice self-damage)
- **Strategic (≤100 HP)**: Arcane Missile (3×dice) or Shield Barrier (2×dice defense), NO Chaos Bolt
- Single spell per turn

#### 3. Hybrid Mode (Dual-Class)
User specifies hybrid mode, AI chooses BOTH actions:
- **Aggressive (>100 HP)**: Double offensive (two-handed + Chaos Bolt)
- **Strategic (≤100 HP)**: Balanced (shield defense + safe spell)
- TWO actions per turn
- Requires TWO dice rolls
- Most powerful mode

### Health System

- **Starting Health**: 250 HP (2.5x heroes)
- **Character ID**: "enemy_main"
- **Tactical Switch**: Behavior changes at 100 HP threshold
- **Defeated at**: 0 HP

## AI Behavior

### Aggressive Stance (>100 HP)
- Arrogant and taunting
- Maximizes damage output
- Ignores defensive options
- Uses Chaos Bolt willingly
- Two-handed sword preference
- "Crush you with overwhelming power!"

### Strategic Stance (≤100 HP)
- Calculating and cautious
- Balances offense/defense
- Avoids self-damage (no Chaos Bolt)
- Considers shield for protection
- "Strategy will prevail where brute force failed!"

## Prerequisites

- Java 17 or higher
- Python 3.13+ (for MCP servers)
- Google Gemini API Key
- `uv` Python package manager

## Running the Enemy

1. Navigate to the `enemy` directory:

    ```bash
    cd agents/enemy
    ```

2. Create a .env file:

   ```bash
   cp .env.example .env
   ```

   Update with your Google AI Studio API Key:

   ```bash
   QUARKUS_LANGCHAIN4J_AI_GEMINI_API_KEY=your_api_key_here
   ```

3. Install the MCP servers (if not already done):

   ```bash
   # All warrior/wizard MCP servers need to be installed
   # See warrior/wizard agent READMEs for installation
   ```

4. Run the Enemy Agent:

   **NOTE:** By default, the agent will start on port 10006.

   ```bash
   mvn quarkus:dev
   ```

5. Connect using an A2A client:

    ```bash
    cd samples/python/hosts/cli
    uv run . --agent http://localhost:10006
    ```

## Example Interactions

### Aggressive Warrior Mode (250 HP)
```
User: "Use warrior mode"

Enemy (Aggressive AI):
  "Foolish heroes! I crush you with overwhelming force!
  Two-handed grip for maximum carnage!
  Roll the dice for my devastating attack!"

User: "15"

Enemy: "Attack: 90 damage! Defense: 90!
        Your pathetic defenses mean nothing!
        Health: 250/250 HP"
```

### Strategic Wizard Mode (85 HP)
```
User: "Use wizard mode"

Enemy (Strategic AI):
  "I must be cunning to survive... Chaos Bolt is too risky now.
  Arcane Missile - a calculated, safe approach.
  Roll the dice."

User: "10"

Enemy: "Arcane Missile: 30 damage.
        Every move counts now...
        Health: 85/250 HP"
```

### Aggressive Hybrid Mode (180 HP)
```
User: "Use hybrid mode"

Enemy (Aggressive AI):
  "Witness my full power! DUAL ASSAULT!
  Action 1: Two-handed sword strike!
  Action 2: Chaos Bolt devastation!
  Roll TWO dice - first for sword, second for spell!"

User: "12" then "14"

Enemy: "Sword: 72 damage! Chaos Bolt: 140 damage!
        Total: 212 damage dealt! Self-damage: 14 HP.
        You stand no chance!
        Health: 166/250 HP"
```

### Strategic Hybrid Mode (95 HP)
```
User: "Use hybrid mode"

Enemy (Strategic AI):
  "I must balance aggression with survival.
  Action 1: One-handed sword with shield for defense.
  Action 2: Arcane Missile for safe damage.
  Roll TWO dice..."

User: "8" then "11"

Enemy: "Sword: 24 damage, Shield: 40 defense.
        Arcane Missile: 33 damage.
        Total: 57 damage, 40 defense.
        Strategy will prevail!
        Health: 95/250 HP"
```

## MCP Servers Used

The enemy uses SIX MCP servers (all combat tools):
- **Sword MCP**: attack() and defend()
- **Shield MCP**: block()
- **Enchantment Defense**: shield_barrier()
- **Enchantment Safe Attack**: arcane_missile()
- **Enchantment Risky Attack**: chaos_bolt()
- **Health Manager**: Health tracking

## Architecture

**Dual AI System:**
```
EnemyAgentExecutorProducer
├─ Checks enemy health (>100 or ≤100)
├─ Routes to EnemyAgentAggressive (arrogant, offensive)
└─ OR routes to EnemyAgentStrategic (cautious, balanced)
```

**User Control:**
- User selects combat mode (warrior/wizard/hybrid)

**AI Control:**
- AI chooses specific tactics within that mode
- AI adapts based on health threshold

## Tactical Summary

| Mode | Aggressive (>100 HP) | Strategic (≤100 HP) |
|------|---------------------|---------------------|
| Warrior | Two-handed sword | One-handed + shield |
| Wizard | Chaos Bolt | Arcane Missile / Shield Barrier |
| Hybrid | Sword + Chaos Bolt | Shield + Safe spell |

## Disclaimer

Important: The sample code provided is for demonstration purposes and illustrates the mechanics of the Agent-to-Agent (A2A) protocol. When building production applications, treat any agent operating outside your direct control as a potentially untrusted entity.

All data received from external agents should be validated and sanitized to prevent security vulnerabilities.
