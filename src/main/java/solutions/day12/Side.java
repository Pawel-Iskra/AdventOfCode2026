package solutions.day12;

public enum Side {
    TOP,
    LEFT,
    RIGHT,
    BOTTOM;

    Side getOppositeSide() {
        return switch (this) {
            case TOP -> BOTTOM;
            case LEFT -> RIGHT;
            case RIGHT -> LEFT;
            case BOTTOM -> TOP;
        };
    }
}
