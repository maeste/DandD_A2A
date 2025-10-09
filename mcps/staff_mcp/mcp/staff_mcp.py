from mcp.server.fastmcp import FastMCP


# Initialize FastMCP server
mcp = FastMCP('staff')


@mcp.tool()
def staff_strike(dice_roll: int) -> int:
    """Strike with the druid's staff - pure offensive attack.

    Args:
        dice_roll: The result of the dice throw.

    Returns:
        The attack damage equal to the dice roll.
    """
    # Input validation
    if not isinstance(dice_roll, int) or dice_roll < 1:
        raise ValueError('dice_roll must be a positive integer')

    return dice_roll


if __name__ == '__main__':
    mcp.run(transport='stdio')
