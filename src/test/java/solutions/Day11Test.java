package solutions;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class Day11Test {

    private static final String PATH_TO_FILE = "src/test/resources/%s";
    private static final String DAY11_TEST_INPUT_FILE = "day11-test-input.txt";

    private final Day11 day11 = new Day11(
            InputReader.getInputLines(PATH_TO_FILE.formatted(DAY11_TEST_INPUT_FILE))
    );


    @Test
    public void testPartOne() {
        // given
        String expected = "3545";

        // when
        String result = day11.solvePartOne();

        // then
        assertThat(result).isEqualTo(expected);
    }

    @Test
    public void testPartTwo() {
        // given
        String expected = "40";

        // when
        String result = day11.solvePartTwo();

        // then
        assertThat(result).isEqualTo(expected);
    }
}