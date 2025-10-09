from mcp.server.fastmcp import FastMCP
from datetime import datetime, timedelta


# Initialize FastMCP server
mcp = FastMCP('healing')

# In-memory cooldown tracking (character_id -> last_use_timestamp)
# In a real implementation, this would be persistent storage
healing_cooldowns = {}

# Cooldown period (1 hour)
COOLDOWN_PERIOD = timedelta(hours=1)


@mcp.tool()
def heal_other(caster_id: str, target_id: str, dice_roll: int) -> dict:
    """Cast a healing spell on another character (or self).

    The first use within an hour is free. Subsequent uses within the same hour
    cause self-damage equal to half the healing amount.

    Args:
        caster_id: ID of the druid casting the spell (e.g., "druid_main").
        target_id: ID of the character to heal (e.g., "warrior_main", "wizard_main").
        dice_roll: The dice roll determining healing amount (positive integer).

    Returns:
        Dictionary with healing amount, self-damage (if any), and cooldown status.
    """
    # Input validation
    if not isinstance(caster_id, str) or not caster_id:
        raise ValueError('caster_id must be a non-empty string')
    if not isinstance(target_id, str) or not target_id:
        raise ValueError('target_id must be a non-empty string')
    if not isinstance(dice_roll, int) or dice_roll < 1:
        raise ValueError('dice_roll must be a positive integer')

    current_time = datetime.now()
    healing_amount = dice_roll
    self_damage = 0
    on_cooldown = False

    # Check if this is a repeat use within cooldown period
    if caster_id in healing_cooldowns:
        last_use = healing_cooldowns[caster_id]
        time_since_last_use = current_time - last_use

        if time_since_last_use < COOLDOWN_PERIOD:
            # On cooldown - apply self-damage
            on_cooldown = True
            self_damage = dice_roll // 2  # Half of healing amount (integer division)

    # Update the last use timestamp
    healing_cooldowns[caster_id] = current_time

    # Calculate time until next free heal
    next_free_heal = current_time + COOLDOWN_PERIOD

    return {
        'caster_id': caster_id,
        'target_id': target_id,
        'healing_amount': healing_amount,
        'self_damage': self_damage,
        'on_cooldown': on_cooldown,
        'cooldown_triggered': on_cooldown,
        'next_free_heal': next_free_heal.isoformat(),
        'spell': 'heal_other',
        'message': f'Healed {target_id} for {healing_amount} HP. '
                   f'Self-damage: {self_damage} HP.' if on_cooldown
                   else f'Healed {target_id} for {healing_amount} HP. No self-damage (first use in cooldown period).'
    }


@mcp.tool()
def check_healing_cooldown(caster_id: str) -> dict:
    """Check the healing spell cooldown status for a druid.

    Args:
        caster_id: ID of the druid to check.

    Returns:
        Dictionary with cooldown status and time information.
    """
    if not isinstance(caster_id, str) or not caster_id:
        raise ValueError('caster_id must be a non-empty string')

    current_time = datetime.now()

    if caster_id not in healing_cooldowns:
        return {
            'caster_id': caster_id,
            'on_cooldown': False,
            'next_use_free': True,
            'message': 'No healing spells cast yet. Next heal will be free.'
        }

    last_use = healing_cooldowns[caster_id]
    time_since_last_use = current_time - last_use
    on_cooldown = time_since_last_use < COOLDOWN_PERIOD

    if on_cooldown:
        time_remaining = COOLDOWN_PERIOD - time_since_last_use
        next_free_heal = last_use + COOLDOWN_PERIOD

        return {
            'caster_id': caster_id,
            'on_cooldown': True,
            'next_use_free': False,
            'time_remaining_seconds': int(time_remaining.total_seconds()),
            'time_remaining_minutes': int(time_remaining.total_seconds() / 60),
            'next_free_heal': next_free_heal.isoformat(),
            'message': f'Healing on cooldown. Next free heal in {int(time_remaining.total_seconds() / 60)} minutes.'
        }
    else:
        return {
            'caster_id': caster_id,
            'on_cooldown': False,
            'next_use_free': True,
            'message': 'Cooldown expired. Next heal will be free.'
        }


if __name__ == '__main__':
    mcp.run(transport='stdio')
