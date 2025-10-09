# D&D Health Manager MCP Server

A Model Context Protocol (MCP) server that manages health points for D&D characters.

## Features

This MCP server provides health management tools for D&D characters:

- **initialize_health**: Set up a character with initial health points
- **apply_damage**: Apply damage to reduce character health
- **heal**: Restore character health (up to max)
- **get_health**: Check current health status

## Installation

```bash
cd mcp
pip install -e .
```

## Usage

```bash
python health_manager_mcp.py
```

## Tools

### initialize_health(character_id: str, max_health: int) -> dict

Initialize a character's health tracking.

**Parameters:**
- `character_id`: Unique character identifier (e.g., "warrior_1", "wizard_1")
- `max_health`: Maximum health points

**Returns:** Character health status

**Example:**
```python
initialize_health("wizard_1", 100)
# Returns: {'character_id': 'wizard_1', 'current_health': 100, 'max_health': 100, 'status': 'initialized'}
```

### apply_damage(character_id: str, damage: int) -> dict

Apply damage to a character.

**Parameters:**
- `character_id`: Character identifier
- `damage`: Damage amount (non-negative)

**Returns:** Updated health status with alive/defeated status

**Example:**
```python
apply_damage("wizard_1", 15)
# Returns: {'character_id': 'wizard_1', 'damage_taken': 15, 'current_health': 85, 'max_health': 100, 'is_alive': True, 'status': 'alive'}
```

### heal(character_id: str, healing: int) -> dict

Heal a character (cannot exceed max health).

**Parameters:**
- `character_id`: Character identifier
- `healing`: Healing amount (non-negative)

**Returns:** Updated health status

**Example:**
```python
heal("wizard_1", 20)
# Returns: {'character_id': 'wizard_1', 'healing_applied': 20, 'current_health': 100, 'max_health': 100, 'status': 'healed'}
```

### get_health(character_id: str) -> dict

Query current health status.

**Parameters:**
- `character_id`: Character identifier

**Returns:** Current health information with percentage

**Example:**
```python
get_health("wizard_1")
# Returns: {'character_id': 'wizard_1', 'current_health': 85, 'max_health': 100, 'health_percentage': 85, 'is_alive': True, 'status': 'alive'}
```

## Requirements

- Python >= 3.13
- mcp >= 1.5.0

## Notes

- Health is stored in-memory (resets when server restarts)
- Characters must be initialized before other operations
- Health cannot go below 0 or above max
- When health reaches 0, status changes to 'defeated'
