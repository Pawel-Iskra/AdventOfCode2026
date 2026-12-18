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

        int rowOffset() {
            return rowOffset;
        }

        int colOffset() {
            return colOffset;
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
    private static final char DAMAGED_TRACE_TO_DEDUCE = '.';
    private static final char VERTICAL = '|';
    private static final char HORIZONTAL = '-';
    private static final char BELOW_RIGHT = 'F';
    private static final char BELOW_LEFT = '7';
    private static final char ABOVE_RIGHT = 'L';
    private static final char ABOVE_LEFT = 'J';
    private static final Set<Character> ALL_SHAPES = Set.of(
            VERTICAL, HORIZONTAL, BELOW_RIGHT, BELOW_LEFT, ABOVE_RIGHT, ABOVE_LEFT
    );
    private static final Map<Character, List<Direction>> CONNECTIONS_MAP = Map.of(
            VERTICAL, List.of(Direction.UP, Direction.DOWN),
            HORIZONTAL, List.of(Direction.LEFT, Direction.RIGHT),
            BELOW_RIGHT, List.of(Direction.DOWN, Direction.RIGHT),
            BELOW_LEFT, List.of(Direction.DOWN, Direction.LEFT),
            ABOVE_RIGHT, List.of(Direction.UP, Direction.RIGHT),
            ABOVE_LEFT, List.of(Direction.UP, Direction.LEFT)
    );
    private static final Map<Character, Integer> BASE_PRINT_TIME_MAP = Map.of(
            VERTICAL, 2,
            HORIZONTAL, 3,
            BELOW_RIGHT, 5,
            BELOW_LEFT, 7,
            ABOVE_RIGHT, 11,
            ABOVE_LEFT, 13
    );

    private final int rows;
    private final int cols;
    private final char[][] board;
    private final List<String> inputData;
    private int allPossibleTraceTilesCount;

    public Day09(List<String> inputData) {
        super(DAY_NAME, DAY_NUMBER);
        this.inputData = inputData;
        this.rows = inputData.size();
        this.cols = inputData.getFirst().length();
        this.board = new char[rows][cols];
    }


    @Override
    protected void prepareData() {
        allPossibleTraceTilesCount = 0;
        for (int i = 0; i < rows; i++) {
            String line = inputData.get(i);
            for (int j = 0; j < cols; j++) {
                char currentChar = line.charAt(j);
                board[i][j] = currentChar;
                if (currentChar != OBSTRUCTION) allPossibleTraceTilesCount++;
            }
        }
    }


    @Override
    protected String partOne() {
        fillBoardWithDeducedTiles();
//        printBoard();
        long printTime = calculateBoardPrintTime();
        return String.valueOf(printTime);
    }


    // introduced list of deducedTiles for partTwo reuse
    private List<Integer> fillBoardWithDeducedTiles() {
        List<Integer> changedTilesAsVertices = new ArrayList<>();
        boolean anyDeduced;
        do {
            anyDeduced = false;
            for (int row = 0; row < rows; row++) {
                for (int col = 0; col < cols; col++) {
                    if (board[row][col] != DAMAGED_TRACE_TO_DEDUCE) continue;

                    List<Character> candidateShapesForCurrentTile = getValidPossibleShapes(row, col);
                    if (candidateShapesForCurrentTile.size() == 1) {
                        board[row][col] = candidateShapesForCurrentTile.getFirst();
                        changedTilesAsVertices.add(row * cols + col);
                        anyDeduced = true;
                    }
                }
            }
        } while (anyDeduced);
        return changedTilesAsVertices;
    }

    private List<Character> getValidPossibleShapes(int row, int col) {
        List<Character> candidateShapes = new ArrayList<>();
        for (char shape : ALL_SHAPES) {
            if (isValidCandidateShape(row, col, shape)) {
                candidateShapes.add(shape);
            }
        }
        return candidateShapes;
    }

    // check known constraints
    private boolean isValidCandidateShape(int currentRow, int currentCol, char candidateShape) {
        List<Direction> candidateShapeConnections = CONNECTIONS_MAP.get(candidateShape);
        for (Direction direction : DIRECTIONS) { // positions: up, down, left, right
            int nextRow = currentRow + direction.rowOffset();
            int nextCol = currentCol + direction.colOffset();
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
                // 2. cannot connect to '#'
                if (candidateShapeHasConnectionToNextTileFromDir) {
                    return false;
                }
                continue;
            }
            if (nextShapeFromCurrentDir == DAMAGED_TRACE_TO_DEDUCE) {
                // 3. possible
                continue;
            }
            Direction oppositeDirection = direction.getOppositeDir();
            List<Direction> nextTileShapeConnections = CONNECTIONS_MAP.get(nextShapeFromCurrentDir);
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

    private long calculateBoardPrintTime() {
        long sum = 0;
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                sum += getTilePrintTime(i, j);
            }
        }
        return sum;
    }

    private long getTilePrintTime(int row, int col) {
        char tile = board[row][col];
        if (tile == OBSTRUCTION || tile == DAMAGED_TRACE_TO_DEDUCE) return 0;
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


    @Override
    protected String partTwo() {
        if (!buildBoardAsOneCircuit()) {
            throw new IllegalStateException("Not able to build one circuit in all board");
        }
        long printTime = calculateBoardPrintTime();
        return String.valueOf(printTime);
    }


    private enum BoardStatus {
        INVALID, INCOMPLETE, COMPLETE
    }

    private record TileChoice(int row, int col, List<Character> possibleShapes) {
    }

    private record Position(int row, int col) {
    }

    private boolean buildBoardAsOneCircuit() {
        if (hasInvalidConnectionOrInnerCircuit()) return false;

        BoardStatus boardStatus = checkBoardForCorrectnessAndOneCircuit();
        return switch (boardStatus) {
            case COMPLETE -> true;
            case INVALID -> false;
            case INCOMPLETE -> tryBuildAllBoardAsOneCircuit();
        };
    }

    private boolean tryBuildAllBoardAsOneCircuit() {
        TileChoice bestTileToDeduce = findBestTileToBeDeduced();
        if (bestTileToDeduce == null || bestTileToDeduce.possibleShapes().isEmpty()) return false;
        for (char possibleShape : bestTileToDeduce.possibleShapes()) {
            List<Integer> changedTiles = new ArrayList<>(); // as vertices
            setTileInBoardAndAddToChanged(bestTileToDeduce.row(), bestTileToDeduce.col(), possibleShape, changedTiles);
            changedTiles.addAll(fillBoardWithDeducedTiles());
            if (buildBoardAsOneCircuit()) {
                return true;
            }
            rollbackChangedTilesInBoard(changedTiles);
        }
        return false;
    }

    private boolean hasInvalidConnectionOrInnerCircuit() {
        boolean[][] visited = new boolean[rows][cols];
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                char currentShape = board[row][col];
                if (currentShape == OBSTRUCTION || currentShape == DAMAGED_TRACE_TO_DEDUCE || visited[row][col]) {
                    continue;
                }
                int currentComponentSize = 0;
                Queue<int[]> currentQueue = new ArrayDeque<>();
                currentQueue.add(new int[]{row, col});
                visited[row][col] = true;
                boolean closed = true;
                while (!currentQueue.isEmpty()) {
                    int[] currentTileShape = currentQueue.poll();
                    int currentRow = currentTileShape[0];
                    int currentCol = currentTileShape[1];
                    currentComponentSize++;
                    List<Direction> currentTileShapeDirections = CONNECTIONS_MAP.get(board[currentRow][currentCol]);
                    for (Direction direction : currentTileShapeDirections) {
                        int nextRow = currentRow + direction.rowOffset();
                        int nextCol = currentCol + direction.colOffset();
                        if (!isInsideBoard(nextRow, nextCol) || board[nextRow][nextCol] == OBSTRUCTION) return true;
                        char nextTile = board[nextRow][nextCol];
                        if (nextTile == DAMAGED_TRACE_TO_DEDUCE) {
                            closed = false;
                            continue;
                        }
                        if (!checkConnectionFromCurrentToNextShape(direction, nextTile)) {
                            return true;
                        }
                        if (!visited[nextRow][nextCol]) {
                            visited[nextRow][nextCol] = true;
                            currentQueue.add(new int[]{nextRow, nextCol});
                        }
                    }
                }
                if (closed && (currentComponentSize < allPossibleTraceTilesCount)) {
                    return true;
                }
            }
        }
        return false;
    }

    private BoardStatus checkBoardForCorrectnessAndOneCircuit() {
        Optional<Position> startTileOptional = getStartTile();
        if (startTileOptional.isEmpty()) return BoardStatus.INVALID;
        Position startTile = startTileOptional.get();
        boolean[][] visited = new boolean[rows][cols];
        int currentRow = startTile.row();
        int currentCol = startTile.col();
        Direction directionToGo = CONNECTIONS_MAP
                .get(board[currentRow][currentCol])
                .getLast();
        int visitedCount = 0;
        while (true) {
            if (visited[currentRow][currentCol]) return BoardStatus.INVALID;
            visited[currentRow][currentCol] = true;
            visitedCount++;
            int nextRow = currentRow + directionToGo.rowOffset();
            int nextCol = currentCol + directionToGo.colOffset();
            if (!isInsideBoard(nextRow, nextCol)) return BoardStatus.INVALID;

            char nextShape = board[nextRow][nextCol];
            if (nextShape == OBSTRUCTION) return BoardStatus.INVALID;
            if (nextShape == DAMAGED_TRACE_TO_DEDUCE) return BoardStatus.INCOMPLETE;
            if (!checkConnectionFromCurrentToNextShape(directionToGo, nextShape)) return BoardStatus.INVALID;

            if (nextRow == startTile.row() && nextCol == startTile.col()) {
                return visitedCount == allPossibleTraceTilesCount
                        ? BoardStatus.COMPLETE
                        : BoardStatus.INVALID;
            }
            Direction cameFrom = directionToGo.getOppositeDir();
            directionToGo = getNextDirection(cameFrom, nextShape);
            currentRow = nextRow;
            currentCol = nextCol;
        }
    }

    private Optional<Position> getStartTile() {
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                char tile = board[row][col];
                if (tile != OBSTRUCTION && tile != DAMAGED_TRACE_TO_DEDUCE) {
                    return Optional.of(new Position(row, col));
                }
            }
        }
        return Optional.empty();
    }

    private Direction getNextDirection(Direction cameFrom, char nextShape) {
        List<Direction> nextShapeDirections = CONNECTIONS_MAP.get(nextShape);
        return nextShapeDirections.getFirst() == cameFrom
                ? nextShapeDirections.getLast()
                : nextShapeDirections.getFirst();
    }

    // minimum remaining values choice
    private TileChoice findBestTileToBeDeduced() {
        TileChoice bestTileToDeduce = null;
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                if (board[row][col] != DAMAGED_TRACE_TO_DEDUCE) continue;

                List<Character> possibleShapes = getValidPossibleShapes(row, col);
                if (possibleShapes.isEmpty()) {
                    return new TileChoice(row, col, List.of());
                }
                if (bestTileToDeduce == null || possibleShapes.size() < bestTileToDeduce.possibleShapes().size()) {
                    bestTileToDeduce = new TileChoice(row, col, possibleShapes);
                }
                if (possibleShapes.size() == 2) {
                    return bestTileToDeduce;  // cannot get less than 2
                }
            }
        }
        return bestTileToDeduce;
    }

    private boolean checkConnectionFromCurrentToNextShape(Direction directionFromCurrentToNextShape, char nextShape) {
        return CONNECTIONS_MAP
                .get(nextShape)
                .contains(directionFromCurrentToNextShape.getOppositeDir());
    }

    private void setTileInBoardAndAddToChanged(int row, int col, char shape, List<Integer> changedTiles) {
        board[row][col] = shape;
        changedTiles.add(row * cols + col);
    }

    private void rollbackChangedTilesInBoard(List<Integer> changedTiles) {
        for (int vertexOfChangedTile : changedTiles) {
            int row = vertexOfChangedTile / cols;
            int col = vertexOfChangedTile % cols;
            board[row][col] = DAMAGED_TRACE_TO_DEDUCE;
        }
    }

}
