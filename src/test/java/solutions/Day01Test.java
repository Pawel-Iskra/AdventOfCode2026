package solutions;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class Day01Test {

    private static final String PATH_TO_FILE = "src/test/resources/%s";
    private static final String DAY01_TEST_INPUT_FILE = "day01-test-input.txt";
    
    private final Day01 day01 = new Day01(
            InputReader.getInputLines(PATH_TO_FILE.formatted(DAY01_TEST_INPUT_FILE))
    );


    @Test
    public void testPartOne() {
        // given
        String expected = "186276";

        // when
        String result = day01.solvePartOne();

        // then
        assertThat(result).isEqualTo(expected);
    }

    @Test
    public void testPartTwo() {
        // given
        String expected = "193050";

        // when
        String result = day01.solvePartTwo();

        // then
        assertThat(result).isEqualTo(expected);
    }


}