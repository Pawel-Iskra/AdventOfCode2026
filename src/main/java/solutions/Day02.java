package solutions;

import java.util.List;

public class Day02 extends AbstractDay {

    private static final int DAY_NUMBER = 2;
    private static final String DAY_NAME = "Fulminating Farmland";
    private static final String COLORS = "roygbv";

    private char[] commands;
    private final List<String> inputData;

    public Day02(List<String> inputData) {
        super(DAY_NAME, DAY_NUMBER);
        this.inputData = inputData;
    }


    @Override
    protected void prepareData() {
        commands = inputData.getFirst().strip().toCharArray();
    }

    @Override
    protected String partOne() {
        int length = COLORS.length();
        int moves = 0;
        int start = 0;
        for (char command : commands) {
            int end = COLORS.indexOf(command);
            int diff = (end - start) <= 0 ? length - Math.abs(end - start) : (end - start);
            moves += diff;
            start = end;
        }
        return String.valueOf(moves);
    }

    @Override
    protected String partTwo() {
        int length = COLORS.length();
        int[] counters = new int[length];
        for (char command : commands) {
            counters[COLORS.indexOf(command)]++;
        }
        int maxMoves = 0;
        maxMoves += length * counters[0];
        int start = 0;
        for (int end = length - 1; end >= 1; end--) {
            if (counters[end] == 0) continue;
            int currentMove = (end - start) <= 0 ? length - Math.abs(end - start) : (end - start);
            maxMoves += currentMove;
            maxMoves += length * (counters[end] - 1);
            start = end;
        }
        return String.valueOf(maxMoves);
    }
}
