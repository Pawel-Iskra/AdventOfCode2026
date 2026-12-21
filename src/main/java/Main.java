import solutions.*;
import solutions.day12.Day12;

import java.util.List;

public class Main {

    private static final String RESOURCES_DIR = "src/main/resources/";
    private static final String DAY_INPUT_FILE_TEMPLATE = "day%02d-input.txt";
    private static final List<Integer> AVAILABLE_DAYS = List.of(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12);


    public static void main(String[] args) {
        if (args.length == 0 || "all".equalsIgnoreCase(args[0].replaceAll("[^a-zA-Z]", ""))) {
            runAllDays();
            return;
        }
        runSelectedDay(Integer.parseInt(args[0].replaceAll("\\D", "")));
    }


    private static void runAllDays() {
        AVAILABLE_DAYS.forEach(Main::runSelectedDay);
    }

    private static void runSelectedDay(int dayNumber) {
        if (!AVAILABLE_DAYS.contains(dayNumber)) {
            throw new IllegalArgumentException(dayNumber > 12
                    ? "Day %s is out of scope of Advent of Code 2026 event (12 days)".formatted(dayNumber)
                    : "Day %s is not yet solved. Available days: %s".formatted(dayNumber, AVAILABLE_DAYS));
        }
        String inputFile = RESOURCES_DIR + DAY_INPUT_FILE_TEMPLATE.formatted(dayNumber);
        List<String> inputLines = InputReader.getInputLines(inputFile);

        switch (dayNumber) {
            case 1 -> new Day01(inputLines).solveDay();
            case 2 -> new Day02(inputLines).solveDay();
            case 3 -> new Day03(inputLines).solveDay();
            case 4 -> new Day04(inputLines).solveDay();
            case 5 -> new Day05(inputLines).solveDay();
            case 6 -> new Day06(inputLines).solveDay();
            case 7 -> new Day07(inputLines).solveDay();
            case 8 -> new Day08(inputLines).solveDay();
            case 9 -> new Day09(inputLines).solveDay();
            case 10 -> new Day10(inputLines).solveDay();
            case 11 -> new Day11(inputLines).solveDay();
            case 12 -> new Day12(inputLines).solveDay();
            default -> throw new IllegalArgumentException("Unknown dayNumber: " + dayNumber);
        }
    }

}
