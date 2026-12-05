import solutions.Day01;
import solutions.InputReader;

public class Main {

    private static final String RESOURCES_DIR = "src/main/resources/";
    private static final String DAY01_INPUT_FILE = "day01-input.txt";


    public static void main() {
        Day01 day01 = new Day01(InputReader.getInputLines(RESOURCES_DIR + DAY01_INPUT_FILE));
        day01.solveDay();
    }
}
