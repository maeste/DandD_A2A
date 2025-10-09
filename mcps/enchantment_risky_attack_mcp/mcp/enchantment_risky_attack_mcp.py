from mcp.server.fastmcp import FastMCP


# Initialize FastMCP server
mcp = FastMCP('enchantment_risky_attack')


@mcp.tool()
def chaos_bolt(dice_throw: int) -> dict:
    """Cast chaos bolt - powerful but risky attack that damages the caster.

    Args:
        dice_throw: The result of the dice throw.

    Returns:
        Dictionary with attack_damage (10 * dice_throw) and self_damage (1 * dice_throw).
    """
    # Input validation
    if not isinstance(dice_throw, int) or dice_throw < 1:
        raise ValueError('dice_throw must be a positive integer')

    return {
        'attack_damage': 10 * dice_throw,
        'self_damage': 1 * dice_throw,
        'spell': 'chaos_bolt'
    }


if __name__ == '__main__':
    mcp.run(transport='stdio')
