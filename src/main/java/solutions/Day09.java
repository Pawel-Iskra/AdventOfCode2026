package solutions;

import java.util.*;


public class Day09 extends AbstractDay {

    private static final int DAY_NUMBER = 9;
    private static final String DAY_NAME = "Peaceful Parlor";

    private enum Direction {
        UP(-1, 0),
        DOWN(1, 0),
        LEFT(0, -1),
        RIGHT(0, 1);

        private final int rowOffset;
        private final int colOffset;

        Direction(int rowOffset, int colOffset) {
            this.rowOffset = rowOffset;
            this.colOffset = colOffset;
        }

        Direction getOppositeDir() {
            return switch (this) {
                case UP -> DOWN;
                case DOWN -> UP;
                case LEFT -> RIGHT;
                case RIGHT -> LEFT;
            };
        }

    }

    private static final Direction[] DIRECTIONS = Direction.values();
    private static final int TOP_EDGE_FACTOR = 1;
    private static final int LEFT_EDGE_FACTOR = 1000;
    private static final char OBSTRUCTION = '#';
    private static final char DAMAGED = '.';
    private static final char VERTICAL = '|';
    private static final char HORIZONTAL = '-';
    private static final char BELOW_RIGHT = 'F';
    private static final char BELOW_LEFT = '7';
    private static final char ABOVE_RIGHT = 'L';
    private static final char ABOVE_LEFT = 'J';
    private static final Set<Character> ALL_SHAPES = Set.of(
            VERTICAL, HORIZONTAL, BELOW_RIGHT, BELOW_LEFT, ABOVE_RIGHT, ABOVE_LEFT
    );
    private static final Map<Character, Set<Direction>> CONNECTIONS_MAP = Map.of(
            VERTICAL, Set.of(Direction.UP, Direction.DOWN),
            HORIZONTAL, Set.of(Direction.LEFT, Direction.RIGHT),
            BELOW_RIGHT, Set.of(Direction.DOWN, Direction.RIGHT),
            BELOW_LEFT, Set.of(Direction.DOWN, Direction.LEFT),
            ABOVE_RIGHT, Set.of(Direction.UP, Direction.RIGHT),
            ABOVE_LEFT, Set.of(Direction.UP, Direction.LEFT)
    );
    private static final Map<Character, Integer> BASE_PRINT_TIME_MAP = new HashMap<>(Map.of(
            VERTICAL, 2,
            HORIZONTAL, 3,
            BELOW_RIGHT, 5,
            BELOW_LEFT, 7,
            ABOVE_RIGHT, 11,
            ABOVE_LEFT, 13
    ));

    private final int rows;
    private final int cols;
    private final char[][] board;
    private final List<String> inputData;

    public Day09(List<String> inputData) {
        super(DAY_NAME, DAY_NUMBER);
        this.inputData = inputData;
        this.rows = inputData.size();
        this.cols = inputData.getFirst().length();
        this.board = new char[rows][cols];
    }


    @Override
    protected void prepareData() {
        for (int i = 0; i < rows; i++) {
            board[i] = inputData.get(i).toCharArray();
        }
    }


    @Override
    protected String partOne() {
        while (true) {
            boolean anyFilled = fillBoardWithDeducedTiles();
            if (!anyFilled) break;
        }
//        printBoard();
        long printTime = calculateBoardPrintTime();
        return String.valueOf(printTime);
    }


    private boolean fillBoardWithDeducedTiles() {
        boolean changed = false;
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {

                if (board[row][col] != DAMAGED) continue;

                List<Character> candidateShapesForCurrentTile = new ArrayList<>();
                for (char candidateShape : ALL_SHAPES) {
                    if (isValidCandidate(row, col, candidateShape)) {
                        candidateShapesForCurrentTile.add(candidateShape);
                    }
                }
                if (candidateShapesForCurrentTile.size() == 1) {
                    board[row][col] = candidateShapesForCurrentTile.getFirst();
                    changed = true;
                }
            }
        }
        return changed;
    }

    // check known constraints
    private boolean isValidCandidate(int currentRow, int currentCol, char candidateShape) {
        Set<Direction> candidateShapeConnections = CONNECTIONS_MAP.get(candidateShape);
        for (Direction direction : DIRECTIONS) { // positions: up, down, left, right
            int nextRow = currentRow + direction.rowOffset;
            int nextCol = currentCol + direction.colOffset;
            boolean candidateShapeHasConnectionToNextTileFromDir = candidateShapeConnections.contains(direction);
            if (!isInsideBoard(nextRow, nextCol)) {
                // 1. cannot connect to outside the board
                if (candidateShapeHasConnectionToNextTileFromDir) {
                    return false;
                }
                continue;
            }
            char nextShapeFromCurrentDir = board[nextRow][nextCol];
            if (nextShapeFromCurrentDir == OBSTRUCTION) {
                // 2. cannot connect to #
                if (candidateShapeHasConnectionToNextTileFromDir) {
                    return false;
                }
                continue;
            }
            if (nextShapeFromCurrentDir == DAMAGED) {
                // 3. possible
                continue;
            }
            Direction oppositeDirection = direction.getOppositeDir();
            Set<Direction> nextTileShapeConnections = CONNECTIONS_MAP.get(nextShapeFromCurrentDir);
            boolean nextTileShapeHasOppositeConnection = nextTileShapeConnections.contains(oppositeDirection);
            // 4. for existing nextShapeFromCurrentDir cannot be one direction connection.
            //    Both candidateShape and nextShape must have connection to each other or both do not
            if (candidateShapeHasConnectionToNextTileFromDir != nextTileShapeHasOppositeConnection) {
                return false;
            }
        }
        return true;
    }

    private boolean isInsideBoard(int row, int col) {
        return row >= 0 && row < rows && col >= 0 && col < cols;
    }


    @Override
    protected String partTwo() {


        long printTime = calculateBoardPrintTime();
        return String.valueOf(printTime);
    }


    private long calculateBoardPrintTime() {
        long sum = 0;
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                sum += printTime(i, j);
            }
        }
        return sum;
    }

    private long printTime(int row, int col) {
        char tile = board[row][col];
        if (tile == OBSTRUCTION || tile == DAMAGED) return 0;
        long positionFactor = getPositionFactor(row, col);
        int basePrintTime = BASE_PRINT_TIME_MAP.get(tile);
        return basePrintTime * positionFactor;
    }

    private long getPositionFactor(int row, int col) {
        return 1L + row * TOP_EDGE_FACTOR + (long) col * LEFT_EDGE_FACTOR;
    }

    private void printBoard() {
        System.out.println("Current board:");
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                System.out.print(board[i][j] + "");
            }
            System.out.println();
        }
    }
}
