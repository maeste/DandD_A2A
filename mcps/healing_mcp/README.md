# D&D Healing Spell MCP Server

A Model Context Protocol (MCP) server that provides healing magic with cooldown mechanics.

## Features

This MCP server provides healing tools with resource management:

- **heal_other**: Cast healing spell on any character (including self)
- **check_healing_cooldown**: Query current cooldown status

## Cooldown Mechanics

- **First use in 1 hour**: Free, no self-damage
- **Subsequent uses within 1 hour**: Causes self-damage = dice_roll ÷ 2
- **Cooldown period**: 60 minutes from last use

This creates a strategic trade-off: you can heal frequently, but it costs your own health.

## Installation

```bash
cd mcp
pip install -e .
```

## Usage

```bash
python healing_mcp.py
```

## Tools

### heal_other(caster_id: str, target_id: str, dice_roll: int) -> dict

Cast a healing spell on another character.

**Parameters:**
- `caster_id`: Druid's character ID (e.g., "druid_main")
- `target_id`: Character to heal (e.g., "warrior_main", "wizard_main", or "druid_main" for self-heal)
- `dice_roll`: Healing amount (positive integer)

**Returns:** Healing result with self-damage calculation

**Example:**
```python
# First heal - free
heal_other("druid_main", "warrior_main", 10)
# Returns: {'healing_amount': 10, 'self_damage': 0, 'on_cooldown': False, ...}

# Second heal within 1 hour - costs health
heal_other("druid_main", "wizard_main", 12)
# Returns: {'healing_amount': 12, 'self_damage': 6, 'on_cooldown': True, ...}
```

### check_healing_cooldown(caster_id: str) -> dict

Check if the healing spell is on cooldown.

**Parameters:**
- `caster_id`: Druid's character ID

**Returns:** Cooldown status and time information

**Example:**
```python
check_healing_cooldown("druid_main")
# Returns: {'on_cooldown': True, 'time_remaining_minutes': 45, ...}
```

## Requirements

- Python >= 3.13
- mcp >= 1.5.0

## Strategic Considerations

**Free Healing:**
- First heal every hour is free
- Use strategically for critical situations

**Overhealing (with self-damage):**
- Can heal multiple times per hour
- Costs druid's own health
- Trade-off: Help allies vs preserve own health
- Self-damage = 50% of healing given

**Tactical Usage:**
- Monitor cooldown before casting
- Consider if ally's need justifies self-damage
- Can use for burst healing in emergencies
