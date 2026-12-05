package solutions;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

class Day02Test {


    @ParameterizedTest
    @MethodSource("partOneTestsSource")
    public void testPartOne(String inputLine, String expected) {
        // given
        Day02 day02 = new Day02(List.of(inputLine));

        // when
        String result = day02.solvePartOne();

        // then
        assertThat(result).isEqualTo(expected);
    }

    @ParameterizedTest
    @MethodSource("partTwoTestsSource")
    public void testPartTwo(String inputLine, String expected) {
        // given
        Day02 day02 = new Day02(List.of(inputLine));

        // when
        String result = day02.solvePartTwo();

        // then
        assertThat(result).isEqualTo(expected);
    }


    private static Stream<Arguments> partOneTestsSource() {
        return Stream.of(
                Arguments.of("obbvb", "16"),
                Arguments.of("roygbv", "11"),
                Arguments.of("vbgyor", "30"),
                Arguments.of("vvvvvv", "35")
        );
    }

    private static Stream<Arguments> partTwoTestsSource() {
        return Stream.of(
                Arguments.of("rybryb", "32"),
                Arguments.of("vrvbvg", "33"),
                Arguments.of("groovyyoyo", "55"),
                Arguments.of("roygbvroygbvroygbv", "103")
        );

    }
}