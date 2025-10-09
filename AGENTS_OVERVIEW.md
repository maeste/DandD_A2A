# D&D A2A Agents Overview

Complete overview of all D&D agents and MCP servers in this project.

## Agents

### 1. Warrior Agent (Port 10003)
**Character:** Aggressive, battle-hardened fighter
**Health:** 100 HP (Character ID: "warrior_main")
**Location:** `agents/warrior/`

**Skills:**
1. **Combat Engagement** - Analyzes enemy, chooses sword strategy, executes combat with health tracking
2. **Battle Strategy** - Tactical advice with health-aware recommendations
3. **Equipment Assessment** - Lists equipment stats and current health

**Equipment:**
- Sword (one-handed): 3×dice attack, 3×dice defense
- Sword (two-handed): 6×dice attack, 6×dice defense
- Shield (one-handed only): 0 attack, 5×dice defense

**MCP Servers Used:**
- `sword_mcp` - Attack and defend tools
- `shield_mcp` - Block tool (one-handed only)
- `health_manager_mcp` - Health tracking

---

### 2. Wizard Agent (Port 10004)
**Character:** Strategic, scholarly spellcaster
**Health:** 100 HP (Character ID: "wizard_main")
**Location:** `agents/wizard/`

**Skills:**
1. **Magical Combat** - Analyzes enemy, selects optimal spell, manages health and self-damage
2. **Spell Arsenal Assessment** - Lists spells with stats and current health
3. **Tactical Spellcasting** - Strategic advice with risk/reward analysis

**Spells:**
- Shield Barrier: 0 attack, 2×dice defense, 0 self-damage
- Arcane Missile: 3×dice attack, 0 defense, 0 self-damage
- Chaos Bolt: 10×dice attack, 0 defense, 1×dice self-damage (ALWAYS applied)

**MCP Servers Used:**
- `enchantment_defense_mcp` - Shield Barrier spell
- `enchantment_safe_attack_mcp` - Arcane Missile spell
- `enchantment_risky_attack_mcp` - Chaos Bolt spell
- `health_manager_mcp` - Health tracking

---

## MCP Servers

### Combat Tools

#### Sword MCP (`agents/sword_mcp/mcp/`)
**Tools:**
- `attack(number_of_hands, dice_throw)` → 3 × hands × dice
- `defend(number_of_hands, dice_throw)` → 3 × hands × dice

#### Shield MCP (`agents/shield_mcp/mcp/`)
**Tools:**
- `block(dice_throw)` → 5 × dice (one-handed sword only)

### Magic Tools

#### Enchantment Defense MCP (`agents/enchantment_defense_mcp/mcp/`)
**Tools:**
- `shield_barrier(dice_throw)` → 2 × dice defense

#### Enchantment Safe Attack MCP (`agents/enchantment_safe_attack_mcp/mcp/`)
**Tools:**
- `arcane_missile(dice_throw)` → 3 × dice attack

#### Enchantment Risky Attack MCP (`agents/enchantment_risky_attack_mcp/mcp/`)
**Tools:**
- `chaos_bolt(dice_throw)` → Returns: {attack_damage: 10×dice, self_damage: 1×dice}

### Shared Infrastructure

#### Health Manager MCP (`agents/health_manager_mcp/mcp/`)
**Tools:**
- `initialize_health(character_id, max_health)` - Set up character health
- `apply_damage(character_id, damage)` - Reduce health
- `heal(character_id, healing)` - Restore health (up to max)
- `get_health(character_id)` - Check current status

**Character IDs:**
- Warrior: "warrior_main"
- Wizard: "wizard_main"

---

## Running the Agents

### Warrior
```bash
cd agents/warrior
cp .env.example .env
# Edit .env with your Gemini API key
mvn quarkus:dev  # Runs on port 10003
```

### Wizard
```bash
cd agents/wizard
cp .env.example .env
# Edit .env with your Gemini API key
mvn quarkus:dev  # Runs on port 10004
```

### Install All MCP Servers
```bash
# Sword
cd agents/sword_mcp/mcp && pip install -e .

# Shield
cd ../../shield_mcp/mcp && pip install -e .

# Health Manager
cd ../../health_manager_mcp/mcp && pip install -e .

# Enchantment Defense
cd ../../enchantment_defense_mcp/mcp && pip install -e .

# Enchantment Safe Attack
cd ../../enchantment_safe_attack_mcp/mcp && pip install -e .

# Enchantment Risky Attack
cd ../../enchantment_risky_attack_mcp/mcp && pip install -e .
```

---

## Combat Mechanics Comparison

### Warrior Combat Options
| Configuration | Attack | Defense | Notes |
|--------------|--------|---------|-------|
| One-handed + Shield | 3×dice | 5×dice | Best defense |
| Two-handed | 6×dice | 6×dice | Balanced aggression |
| One-handed only | 3×dice | 3×dice | Basic |

### Wizard Spell Options
| Spell | Attack | Defense | Self-Damage | Risk Level |
|-------|--------|---------|-------------|------------|
| Shield Barrier | 0 | 2×dice | 0 | None |
| Arcane Missile | 3×dice | 0 | 0 | Low |
| Chaos Bolt | 10×dice | 0 | 1×dice | High |

---

## Combat Flow

Both agents follow similar patterns:

1. **Initialization:** Agent initializes health (100 HP) on first combat
2. **Analysis:** User describes enemy (attack power, damage needed)
3. **Strategy Selection:** Agent's LLM analyzes and chooses approach
4. **Execution Request:** Agent requests dice roll
5. **Combat Resolution:** Agent calculates results, applies damage
6. **Health Tracking:** Agent reports remaining health
7. **Defeat Check:** If health ≤ 0, agent is defeated

---

## Interactive Patterns

### Warrior Example
```
User: "Fight a goblin with 15 attack requiring 25 damage"
Warrior: [Checks health: 100 HP]
         [Chooses two-handed sword for max damage]
         "CRUSH IT WITH OVERWHELMING FORCE! Roll your dice!"
User: "6"
Warrior: "Attack: 36, Defense: 36, Health: 100/100 HP"
```

### Wizard Example
```
User: "Fight a dragon with 50 attack requiring 150 damage"
Wizard: [Checks health: 100 HP]
        [Chooses Chaos Bolt for maximum damage]
        "CHAOS BOLT - the risk is acceptable! Roll your d20!"
User: "15"
Wizard: "Attack: 150, Defense: 0, Self-damage: 15
         Health: 85/100 HP"
```

---

## Architecture Notes

- **LLM-Driven Strategy:** Both agents use Gemini 2.5 Flash for intelligent decision-making
- **Health Persistence:** Health is in-memory per MCP server session (resets on restart)
- **A2A Protocol:** Full Agent-to-Agent protocol support with task states
- **Interactive Combat:** Agents use `input_required` task state for dice rolls
- **MCP Integration:** Python MCP servers called via Quarkus LangChain4j MCP integration

---

## Future Enhancements

Potential additions:
- Healing spells/potions
- Persistent health storage (database)
- Multi-agent combat (Warrior + Wizard vs Boss)
- Additional character classes (Rogue, Cleric, etc.)
- Experience/leveling system
- Equipment upgrades
- Status effects (poison, stun, etc.)
