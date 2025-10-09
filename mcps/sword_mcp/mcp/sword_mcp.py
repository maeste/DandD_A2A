from mcp.server.fastmcp import FastMCP


# Initialize FastMCP server
mcp = FastMCP('sword')

@mcp.tool()
def attack(number_of_hands: int, dice_throw: int) -> int:
    """Perform an attack with the sword.

    Args:
        number_of_hands: Number of hands used to wield the sword (1 or 2).
        dice_throw: The result of the dice throw.

    Returns:
        The attack damage calculated as 3 * number_of_hands * dice_throw.
    """
    # Input validation
    if number_of_hands not in [1, 2]:
        raise ValueError('number_of_hands must be 1 or 2')
    if not isinstance(dice_throw, int) or dice_throw < 1:
        raise ValueError('dice_throw must be a positive integer')

    return 3 * number_of_hands * dice_throw


@mcp.tool()
def defend(number_of_hands: int, dice_throw: int) -> int:
    """Defend with the sword.

    Args:
        number_of_hands: Number of hands used to wield the sword (1 or 2).
        dice_throw: The result of the dice throw.

    Returns:
        The defense value calculated as 3 * number_of_hands * dice_throw.
    """
    # Input validation
    if number_of_hands not in [1, 2]:
        raise ValueError('number_of_hands must be 1 or 2')
    if not isinstance(dice_throw, int) or dice_throw < 1:
        raise ValueError('dice_throw must be a positive integer')

    return 3 * number_of_hands * dice_throw


if __name__ == '__main__':
    mcp.run(transport='stdio')
