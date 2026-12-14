import solutions.*;

public class Main {

    private static final String RESOURCES_DIR = "src/main/resources/";
    private static final String DAY01_INPUT_FILE = "day01-input.txt";
    private static final String DAY02_INPUT_FILE = "day02-input.txt";
    private static final String DAY03_INPUT_FILE = "day03-input.txt";
    private static final String DAY04_INPUT_FILE = "day04-input.txt";
    private static final String DAY05_INPUT_FILE = "day05-input.txt";
    private static final String DAY06_INPUT_FILE = "day06-input.txt";
    private static final String DAY07_INPUT_FILE = "day07-input.txt";
    private static final String DAY08_INPUT_FILE = "day08-input.txt";
    private static final String DAY10_INPUT_FILE = "day10-input.txt";
    private static final String DAY11_INPUT_FILE = "day11-input.txt";
    private static final String DAY12_INPUT_FILE = "day12-input.txt";


    public static void main() {
        // TODO: improve?

        Day01 day01 = new Day01(InputReader.getInputLines(RESOURCES_DIR + DAY01_INPUT_FILE));
        day01.solveDay();

        Day02 day02 = new Day02(InputReader.getInputLines(RESOURCES_DIR + DAY02_INPUT_FILE));
        day02.solveDay();

        Day03 day03 = new Day03(InputReader.getInputLines(RESOURCES_DIR + DAY03_INPUT_FILE));
        day03.solveDay();

        Day04 day04 = new Day04(InputReader.getInputLines(RESOURCES_DIR + DAY04_INPUT_FILE));
        day04.solveDay();

        Day05 day05 = new Day05(InputReader.getInputLines(RESOURCES_DIR + DAY05_INPUT_FILE));
        day05.solveDay();

        Day06 day06 = new Day06(InputReader.getInputLines(RESOURCES_DIR + DAY06_INPUT_FILE));
        day06.solveDay();

        Day07 day07 = new Day07(InputReader.getInputLines(RESOURCES_DIR + DAY07_INPUT_FILE));
        day07.solveDay();

        Day08 day08 = new Day08(InputReader.getInputLines(RESOURCES_DIR + DAY08_INPUT_FILE));
        day08.solveDay();

        Day10 day10 = new Day10(InputReader.getInputLines(RESOURCES_DIR + DAY10_INPUT_FILE));
        day10.solveDay();

    }
}
