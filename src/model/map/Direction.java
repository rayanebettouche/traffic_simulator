package model.map;

public enum Direction {
    NORTH, EAST, SOUTH, WEST;

    // given from → to，decide the direction
    public static Direction getDirectionBetween(Intersection from, Intersection to) {
        GridCell a = from.getLocation();
        GridCell b = to.getLocation();
        int dx = b.getX() - a.getX();
        int dy = b.getY() - a.getY();

        if (dx == 0 && dy > 0)
            return SOUTH;
        if (dx == 0 && dy < 0)
            return NORTH;
        if (dy == 0 && dx > 0)
            return EAST;
        if (dy == 0 && dx < 0)
            return WEST;

        return null; // invalid direction
    }

    // given from → to，decide the turn direction
    public static TurnDirection calculateTurn(Direction from, Direction to) {
        if (from == null || to == null)
            return null;
        int diff = (to.ordinal() - from.ordinal() + 4) % 4;
        return switch (diff) {
            case 0 -> TurnDirection.STRAIGHT;
            case 1 -> TurnDirection.RIGHT;
            case 3 -> TurnDirection.LEFT;
            default -> null; // U-turn or diagonal
        };
    }
}
