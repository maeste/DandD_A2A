from mcp.server.fastmcp import FastMCP


# Initialize FastMCP server
mcp = FastMCP('shield')


@mcp.tool()
def block(dice_throw: int) -> int:
    """Block an attack with the shield (only usable with one-handed sword).

    Args:
        dice_throw: The result of the dice throw.

    Returns:
        The defense value calculated as 5 * dice_throw (better than sword defense).
    """
    # Input validation
    if not isinstance(dice_throw, int) or dice_throw < 1:
        raise ValueError('dice_throw must be a positive integer')

    return 5 * dice_throw


if __name__ == '__main__':
    mcp.run(transport='stdio')
