from mcp.server.fastmcp import FastMCP


# Initialize FastMCP server
mcp = FastMCP('enchantment_safe_attack')


@mcp.tool()
def arcane_missile(dice_throw: int) -> int:
    """Cast arcane missiles - safe attack spell with no self-damage.

    Args:
        dice_throw: The result of the dice throw.

    Returns:
        The attack damage calculated as 3 * dice_throw.
    """
    # Input validation
    if not isinstance(dice_throw, int) or dice_throw < 1:
        raise ValueError('dice_throw must be a positive integer')

    return 3 * dice_throw


if __name__ == '__main__':
    mcp.run(transport='stdio')
