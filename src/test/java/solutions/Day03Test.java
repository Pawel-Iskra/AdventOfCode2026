package solutions;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

class Day03Test {


    @ParameterizedTest
    @MethodSource("partOneTestsSource")
    public void testPartOne(List<String> inputLines, String expected) {
        // given
        Day03 day03 = new Day03(inputLines);

        // when
        String result = day03.solvePartOne();

        // then
        assertThat(result).isEqualTo(expected);
    }

    @ParameterizedTest
    @MethodSource("partTwoTestsSource")
    public void testPartTwo(List<String> inputLines, String expected) {
        // given
        Day03 day03 = new Day03(inputLines);

        // when
        String result = day03.solvePartTwo();

        // then
        assertThat(result).isEqualTo(expected);
    }


    private static Stream<Arguments> partOneTestsSource() {
        return Stream.of(
                Arguments.of("""
                        #...#
                        .....
                        .....
                        .....
                        #...#
                        """.lines().toList(), "1"),
                Arguments.of("""
                        .#..#
                        .....
                        .....
                        .#..#
                        .....
                        """.lines().toList(), "1"),
                Arguments.of("""
                        #.###
                        .##.#
                        ##.##
                        .#.#.
                        .##.#
                        """.lines().toList(), "1"),
                Arguments.of("""
                        #..#
                        .##.
                        .##.
                        #..#
                        """.lines().toList(), "2"),
                Arguments.of("""
                        .##..
                        .##.#
                        .....
                        #.##.
                        ..##.
                        """.lines().toList(), "2"),
                Arguments.of("""
                        #.#.#
                        .....
                        #.#.#
                        .....
                        #.#.#
                        """.lines().toList(), "5"),
                Arguments.of("""
                        #####
                        #####
                        #####
                        #####
                        #####
                        """.lines().toList(), "30")
        );
    }

    private static Stream<Arguments> partTwoTestsSource() {
        return Stream.of(
                Arguments.of("""
                        #...#
                        .....
                        .....
                        .....
                        #...#
                        """.lines().toList(), "1"),
                Arguments.of("""
                        .#...
                        ....#
                        .....
                        #....
                        ...#.
                        """.lines().toList(), "1"),
                Arguments.of("""
                        ..#..
                        .....
                        #...#
                        .....
                        ..#..
                        """.lines().toList(), "1"),
                Arguments.of("""
                        #..#..#
                        .......
                        .......
                        #..#..#
                        .......
                        .......
                        #..#..#
                        """.lines().toList(), "6"),
                Arguments.of("""
                        ..#....
                        ....#..
                        .#....#
                        ...#...
                        #....#.
                        ..#....
                        ....#..
                        """.lines().toList(), "6"),
                Arguments.of("""
                        #.###
                        .##.#
                        ##.##
                        .#.#.
                        .##.#
                        """.lines().toList(), "5"),
                Arguments.of("""
                        #######
                        #######
                        #######
                        #######
                        #######
                        #######
                        #######
                        """.lines().toList(), "196")
        );
    }

}