package solutions;

import org.junit.jupiter.api.Test;
import solutions.day12.Day12;

import static org.assertj.core.api.Assertions.assertThat;

class Day12Test {

    private static final String PATH_TO_FILE = "src/test/resources/%s";
    private static final String DAY12_TEST_INPUT_FILE = "day12-test-input.txt";

    private final Day12 day12 = new Day12(
            InputReader.getInputLines(PATH_TO_FILE.formatted(DAY12_TEST_INPUT_FILE))
    );


    @Test
    public void testPartOne() {
        // given
        String expected = "19472200";

        // when
        String result = day12.solvePartOne();

        // then
        assertThat(result).isEqualTo(expected);
    }

}