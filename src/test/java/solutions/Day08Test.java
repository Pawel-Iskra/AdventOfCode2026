package solutions;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

class Day08Test {


    @ParameterizedTest
    @MethodSource("partOneTestsSource")
    public void testPartOne(List<String> inputLines, String expected) {
        // given
        Day08 day08 = new Day08(inputLines);

        // when
        String result = day08.solvePartOne();

        // then
        assertThat(result).isEqualTo(expected);
    }

    @ParameterizedTest
    @MethodSource("partTwoTestsSource")
    public void testPartTwo(List<String> inputLines, String expected) {
        // given
        Day08 day08 = new Day08(inputLines);

        // when
        String result = day08.solvePartTwo();

        // then
        assertThat(result).isEqualTo(expected);
    }


    private static Stream<Arguments> partOneTestsSource() {
        return Stream.of(
                Arguments.of("""
                        Seed: abcde
                        Password start: 60
                        Password length: 8
                        """.lines().toList(), "dceacbed")
        );
    }

    private static Stream<Arguments> partTwoTestsSource() {
        return Stream.of(
                Arguments.of("""
                        Seed: abcde
                        Password start: 60
                        Password length: 8
                        """.lines().toList(), "edebcaac")
        );
    }

}