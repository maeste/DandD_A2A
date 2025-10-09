from mcp.server.fastmcp import FastMCP


# Initialize FastMCP server
mcp = FastMCP('health_manager')

# In-memory health storage (character_id -> health_points)
# In a real implementation, this would be persistent storage
character_health = {}


@mcp.tool()
def initialize_health(character_id: str, max_health: int) -> dict:
    """Initialize a character's health points.

    Args:
        character_id: Unique identifier for the character (e.g., "warrior_1", "wizard_1").
        max_health: Maximum health points for this character.

    Returns:
        Dictionary with character_id, current_health, and max_health.
    """
    if not isinstance(character_id, str) or not character_id:
        raise ValueError('character_id must be a non-empty string')
    if not isinstance(max_health, int) or max_health < 1:
        raise ValueError('max_health must be a positive integer')

    character_health[character_id] = {
        'current': max_health,
        'max': max_health
    }

    return {
        'character_id': character_id,
        'current_health': max_health,
        'max_health': max_health,
        'status': 'initialized'
    }


@mcp.tool()
def apply_damage(character_id: str, damage: int) -> dict:
    """Apply damage to a character, reducing their health points.

    Args:
        character_id: Unique identifier for the character.
        damage: Amount of damage to apply (positive integer).

    Returns:
        Dictionary with updated health status.
    """
    if not isinstance(character_id, str) or not character_id:
        raise ValueError('character_id must be a non-empty string')
    if not isinstance(damage, int) or damage < 0:
        raise ValueError('damage must be a non-negative integer')

    if character_id not in character_health:
        raise ValueError(f'Character {character_id} not initialized. Call initialize_health first.')

    health_data = character_health[character_id]
    health_data['current'] = max(0, health_data['current'] - damage)

    is_alive = health_data['current'] > 0

    return {
        'character_id': character_id,
        'damage_taken': damage,
        'current_health': health_data['current'],
        'max_health': health_data['max'],
        'is_alive': is_alive,
        'status': 'alive' if is_alive else 'defeated'
    }


@mcp.tool()
def heal(character_id: str, healing: int) -> dict:
    """Heal a character, restoring health points (cannot exceed max).

    Args:
        character_id: Unique identifier for the character.
        healing: Amount of health to restore (positive integer).

    Returns:
        Dictionary with updated health status.
    """
    if not isinstance(character_id, str) or not character_id:
        raise ValueError('character_id must be a non-empty string')
    if not isinstance(healing, int) or healing < 0:
        raise ValueError('healing must be a non-negative integer')

    if character_id not in character_health:
        raise ValueError(f'Character {character_id} not initialized. Call initialize_health first.')

    health_data = character_health[character_id]
    old_health = health_data['current']
    health_data['current'] = min(health_data['max'], health_data['current'] + healing)
    actual_healing = health_data['current'] - old_health

    return {
        'character_id': character_id,
        'healing_applied': actual_healing,
        'current_health': health_data['current'],
        'max_health': health_data['max'],
        'status': 'healed'
    }


@mcp.tool()
def get_health(character_id: str) -> dict:
    """Get current health status of a character.

    Args:
        character_id: Unique identifier for the character.

    Returns:
        Dictionary with current health information.
    """
    if not isinstance(character_id, str) or not character_id:
        raise ValueError('character_id must be a non-empty string')

    if character_id not in character_health:
        raise ValueError(f'Character {character_id} not initialized. Call initialize_health first.')

    health_data = character_health[character_id]
    is_alive = health_data['current'] > 0

    return {
        'character_id': character_id,
        'current_health': health_data['current'],
        'max_health': health_data['max'],
        'health_percentage': int((health_data['current'] / health_data['max']) * 100),
        'is_alive': is_alive,
        'status': 'alive' if is_alive else 'defeated'
    }


if __name__ == '__main__':
    mcp.run(transport='stdio')
