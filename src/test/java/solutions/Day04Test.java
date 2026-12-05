package solutions;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

class Day04Test {


    @ParameterizedTest
    @MethodSource("partOneTestsSource")
    public void testPartOne(String inputLine, String expected) {
        // given
        Day04 day04 = new Day04(List.of(inputLine));

        // when
        String result = day04.solvePartOne();

        // then
        assertThat(result).isEqualTo(expected);
    }

    @ParameterizedTest
    @MethodSource("partTwoTestsSource")
    public void testPartTwo(String inputLine, String expected) {
        // given
        Day04 day04 = new Day04(List.of(inputLine));

        // when
        String result = day04.solvePartTwo();

        // then
        assertThat(result).isEqualTo(expected);
    }


    private static Stream<Arguments> partOneTestsSource() {
        return Stream.of(
                Arguments.of("rgbrgbrgbr", "3"),
                Arguments.of("?rv", "2"),
                Arguments.of("o??v???y", "5"),
                Arguments.of("??bg?v??", "4"),
                Arguments.of("??b?????", "1"),
                Arguments.of("vvvvvv", "1")
        );
    }

    private static Stream<Arguments> partTwoTestsSource() {
        return Stream.of(
                Arguments.of("rro???g?g?????r???????g???yy?v?o???vb?g???y??v?or????r?o????????r??v?r", "16")
        );

    }
}