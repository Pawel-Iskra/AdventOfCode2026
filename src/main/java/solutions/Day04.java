package solutions;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class Day04 extends AbstractDay {

    private static final int DAY_NUMBER = 4;
    private static final String DAY_NAME = "Perilous Pier";
    private static final char QUESTION_MARK = '?';

    private final List<String> inputData;

    public Day04(List<String> inputData) {
        super(DAY_NAME, DAY_NUMBER);
        this.inputData = inputData;
    }


    @Override
    protected void prepareData() {
        // seems like nothing to prepare for this day :)
    }

    @Override
    protected String partOne() {
        long countInstructions = 0;
        for (String inputLine : inputData) {
            countInstructions += calculateShortestPattern(inputLine);
        }
        return String.valueOf(countInstructions);
    }

    @Override
    protected String partTwo() {
        StringBuilder line = new StringBuilder();
        inputData.forEach(line::append);
        long count = calculateShortestPattern(line.toString());
        return String.valueOf(count);
    }


    private static long calculateShortestPattern(String line) {
        Set<Character> charSet = line.chars()
                .mapToObj(c -> (char) c)
                .collect(Collectors.toSet());
        if (charSet.size() == 1 || (charSet.size() == 2 && charSet.contains(QUESTION_MARK))) return 1;
        int index = 2;
        StringBuilder pattern = new StringBuilder(line.substring(0, index));
        while (!checkPattern(pattern, line)) {
            index++;
            pattern = new StringBuilder(line.substring(0, index));
        }
        return pattern.length();
    }

    private static boolean checkPattern(StringBuilder pattern, String line) {
        for (int i = 0; i < line.length(); i++) {
            char fromPattern = pattern.charAt(i % pattern.length());
            char fromLine = line.charAt(i);
            if (fromPattern != fromLine) {
                if (fromPattern != QUESTION_MARK && fromLine != QUESTION_MARK) return false;
                else if (fromLine != QUESTION_MARK) {
                    pattern.setCharAt(i % pattern.length(), line.charAt(i));
                }
            }
        }
        return true;
    }

}
