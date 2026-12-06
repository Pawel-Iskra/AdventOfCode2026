package solutions;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class Day05Test {

    private static final String BUTTON_LINE ="[9] [*9] [/2] [1->9] [oct] [bksp]";

    private final Day05 day05 = new Day05(List.of(BUTTON_LINE));


    @Test
    public void testPartOne() {
        // given
        String expected = "4268";

        // when
        String result = day05.solvePartOne();

        // then
        assertThat(result).isEqualTo(expected);
    }

    @Test
    public void testPartTwo() {
        String expected = "35332647";

        // when
        String result = day05.solvePartTwo();

        // then
        assertThat(result).isEqualTo(expected);
    }

}