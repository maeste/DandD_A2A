# D&D Sword MCP Server

A Model Context Protocol (MCP) server that provides D&D sword combat tools.

## Features

This MCP server exposes two tools for D&D role-playing game sword mechanics:

- **attack**: Calculate attack damage using the sword
- **defend**: Calculate defense value using the sword

Both tools use the formula: `3 * number_of_hands * dice_throw`

## Installation

```bash
cd mcp
pip install -e .
```

## Usage

The server can be run directly:

```bash
python sword_mcp.py
```

Or configured in your MCP client configuration.

## Tools

### attack(number_of_hands: int, dice_throw: int) -> int

Perform an attack with the sword.

**Parameters:**
- `number_of_hands`: Number of hands used to wield the sword (1 or 2)
- `dice_throw`: The result of the dice throw (positive integer)

**Returns:** Attack damage (3 * number_of_hands * dice_throw)

**Example:**
```python
# Two-handed attack with dice roll of 6
attack(2, 6)  # Returns 36
```

### defend(number_of_hands: int, dice_throw: int) -> int

Defend with the sword.

**Parameters:**
- `number_of_hands`: Number of hands used to wield the sword (1 or 2)
- `dice_throw`: The result of the dice throw (positive integer)

**Returns:** Defense value (3 * number_of_hands * dice_throw)

**Example:**
```python
# One-handed defense with dice roll of 4
defend(1, 4)  # Returns 12
```

## Requirements

- Python >= 3.13
- mcp >= 1.5.0
