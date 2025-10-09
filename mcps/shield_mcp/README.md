# D&D Shield MCP Server

A Model Context Protocol (MCP) server that provides D&D shield defensive tools.

## Features

This MCP server exposes one tool for D&D role-playing game shield mechanics:

- **block**: Defend against attacks using the shield (5 * dice_throw - superior defense)

**Important**: Shield can only be used when wielding a sword with one hand.

## Installation

```bash
cd mcp
pip install -e .
```

## Usage

The server can be run directly:

```bash
python shield_mcp.py
```

Or configured in your MCP client configuration.

## Tools

### block(dice_throw: int) -> int

Block an attack with the shield. Provides superior defense compared to sword-only defense.

**Parameters:**
- `dice_throw`: The result of the dice throw (positive integer)

**Returns:** Defense value (5 * dice_throw)

**Example:**
```python
# Block with dice roll of 4
block(4)  # Returns 20
```

## Requirements

- Python >= 3.13
- mcp >= 1.5.0

## Combat Balance

- **One-handed sword + shield**: Attack = 3 * dice_throw, Defense = 5 * dice_throw (via shield)
- **Two-handed sword**: Attack = 6 * dice_throw, Defense = 6 * dice_throw (via sword)
