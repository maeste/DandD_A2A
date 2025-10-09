from mcp.server.fastmcp import FastMCP


# Initialize FastMCP server
mcp = FastMCP('enchantment_defense')


@mcp.tool()
def shield_barrier(dice_throw: int) -> int:
    """Cast a magical shield barrier for defense.

    Args:
        dice_throw: The result of the dice throw.

    Returns:
        The defense value calculated as 2 * dice_throw.
    """
    # Input validation
    if not isinstance(dice_throw, int) or dice_throw < 1:
        raise ValueError('dice_throw must be a positive integer')

    return 2 * dice_throw


if __name__ == '__main__':
    mcp.run(transport='stdio')
