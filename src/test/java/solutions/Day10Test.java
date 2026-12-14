package solutions;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class Day10Test {

    private static final String PATH_TO_FILE = "src/test/resources/%s";
    private static final String DAY10_TEST_INPUT_FILE = "day10-test-input.txt";

    private final Day10 day10 = new Day10(
            InputReader.getInputLines(PATH_TO_FILE.formatted(DAY10_TEST_INPUT_FILE))
    );


    @Test
    public void testPartOne() {
        // given
        String expected = "48384";

        // when
        String result = day10.solvePartOne();

        // then
        assertThat(result).isEqualTo(expected);
    }

    @Test
    public void testPartTwo() {
        // given
        // 21 * 16 * 34 = 11424
        String expected = "11424";

        // when
        String result = day10.solvePartTwo();

        // then
        assertThat(result).isEqualTo(expected);
    }
}