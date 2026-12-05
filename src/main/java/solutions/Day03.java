package solutions;

import java.util.List;

public class Day03 extends AbstractDay {

    private static final int DAY_NUMBER = 3;
    private static final String DAY_NAME = "Foggy Forest";
    private static final char TREE = '#';

    private final char[][] map;
    private final int rows;
    private final int cols;
    private final List<String> inputData;

    public Day03(List<String> inputData) {
        super(DAY_NAME, DAY_NUMBER);
        this.inputData = inputData;
        this.rows = inputData.size();
        this.cols = inputData.getFirst().length();
        this.map = new char[rows][cols];
    }


    @Override
    protected void prepareData() {
        for (int i = 0; i < rows; i++) {
            map[i] = inputData.get(i).toCharArray();
        }
    }

    @Override
    protected String partOne() {
        int counter = 0;
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                if (map[row][col] == TREE) {
                    counter += countStraightforwardSquaresFromPoint(row, col);
                }
            }
        }
        return String.valueOf(counter);
    }

    @Override
    protected String partTwo() {
        int counter = 0;
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                if (map[row][col] == TREE) {
                    counter += countStraightforwardSquaresFromPoint(row, col);
                    counter += countRotatedSquaresFromPoint(row, col);
                }
            }
        }
        return String.valueOf(counter);
    }


    private int countStraightforwardSquaresFromPoint(int startRow, int startCol) {
        int counter = 0;
        char[] upRow = map[startRow];
        for (int currentCol = startCol + 1; currentCol < cols; currentCol++) {
            if (upRow[currentCol] == TREE) {
                int squareSide = currentCol - startCol;
                if (startRow + squareSide >= rows) continue;
                char[] downRow = map[startRow + squareSide];
                if (downRow[startCol] == TREE && downRow[startCol + squareSide] == TREE) {
                    counter++;
                }
            }
        }
        return counter;
    }

    private int countRotatedSquaresFromPoint(int startRow, int startCol) {
        int counter = 0;
        for (int currentRow = startRow + 1; currentRow < rows; currentRow++) {
            for (int currentCol = startCol + 1; currentCol < cols; currentCol++) {
                if (map[currentRow][currentCol] == '#') {
                    int sideDown = currentRow - startRow;
                    int sideRight = currentCol - startCol;

                    if (startRow - sideRight < 0) continue;
                    char[] rowUp = map[startRow - sideRight];
                    if (startCol + sideDown >= cols) continue;
                    boolean isInLineUp = rowUp[startCol + sideDown] == TREE;

                    char[] lineRight = map[currentRow - sideRight];
                    if (currentCol + sideDown >= cols) continue;
                    boolean isInLineRight = lineRight[currentCol + sideDown] == TREE;

                    if (isInLineRight && isInLineUp) counter++;
                }
            }
        }
        return counter;
    }
}
