# D&D Druid Staff MCP Server

A Model Context Protocol (MCP) server that provides druid staff combat tools.

## Features

This MCP server exposes one tool for D&D druid staff mechanics:

- **staff_strike**: Attack with the druid's wooden staff

## Installation

```bash
cd mcp
pip install -e .
```

## Usage

```bash
python staff_mcp.py
```

## Tools

### staff_strike(dice_roll: int) -> int

Strike an enemy with the druid's staff.

**Parameters:**
- `dice_roll`: The result of the dice throw (positive integer)

**Returns:** Attack damage (equal to dice_roll)

**Example:**
```python
# Staff strike with dice roll of 8
staff_strike(8)  # Returns 8
```

## Requirements

- Python >= 3.13
- mcp >= 1.5.0

## Combat Balance

**Staff Combat:**
- Attack: 1 × dice_roll (direct damage)
- Defense: 0 (no defensive capability)
- Range: Melee

**Strategic Notes:**
- Druids focus on support/healing, not combat
- Staff is a backup option when healing isn't needed
- No defense means druids are vulnerable in direct combat
- Lower damage than warrior/wizard offensive options
