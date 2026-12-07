package solutions;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

class Day06Test {


    @ParameterizedTest
    @MethodSource("partOneTestsSource")
    public void testPartOne(List<String> inputLines, String expected) {
        // given
        Day06 day06 = new Day06(inputLines);

        // when
        String result = day06.solvePartOne();

        // then
        assertThat(result).isEqualTo(expected);
    }

    @ParameterizedTest
    @MethodSource("partTwoTestsSource")
    public void testPartTwo(List<String> inputLines, String expected) {
        // given
        Day06 day06 = new Day06(inputLines);

        // when
        String result = day06.solvePartTwo();

        // then
        assertThat(result).isEqualTo(expected);
    }


    private static Stream<Arguments> partOneTestsSource() {
        return Stream.of(
                Arguments.of("""
                        7-8
                        6-9,8
                        1-4,6
                        5-7,6,2
                        9-2,4
                        3-1
                        8-3
                        """.lines().toList(), "6")
        );
    }

    private static Stream<Arguments> partTwoTestsSource() {
        return Stream.of(
                Arguments.of("""
                        7-8
                        6-9,8
                        1-4,6
                        5-7,6,2
                        9-2,4
                        3-1
                        8-3
                        1->11,20
                        2->10,22
                        3->12,20
                        wantedId->7
                        """.lines().toList(), "12,22")
        );

    }
}