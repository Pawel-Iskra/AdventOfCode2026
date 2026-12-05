import solutions.Day01;
import solutions.Day02;
import solutions.Day03;
import solutions.InputReader;

public class Main {

    private static final String RESOURCES_DIR = "src/main/resources/";
    private static final String DAY01_INPUT_FILE = "day01-input.txt";
    private static final String DAY02_INPUT_FILE = "day02-input.txt";
    private static final String DAY03_INPUT_FILE = "day03-input.txt";


    public static void main() {
        Day01 day01 = new Day01(InputReader.getInputLines(RESOURCES_DIR + DAY01_INPUT_FILE));
        day01.solveDay();

        Day02 day02 = new Day02(InputReader.getInputLines(RESOURCES_DIR + DAY02_INPUT_FILE));
        day02.solveDay();

        Day03 day03 = new Day03(InputReader.getInputLines(RESOURCES_DIR + DAY03_INPUT_FILE));
        day03.solveDay();
    }
}
