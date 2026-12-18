package solutions;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

class Day09Test {


    @ParameterizedTest
    @MethodSource("partOneTestsSource")
    public void testPartOne(List<String> inputLines, String expected) {
        // given
        Day09 day09 = new Day09(inputLines);

        // when
        String result = day09.solvePartOne();

        // then
        assertThat(result).isEqualTo(expected);
    }

    @ParameterizedTest
    @MethodSource("partTwoTestsSource")
    public void testPartTwo(List<String> inputLines, String expected) {
        // given
        Day09 day09 = new Day09(inputLines);

        // when
        String result = day09.solvePartTwo();

        // then
        assertThat(result).isEqualTo(expected);
    }


    private static Stream<Arguments> partOneTestsSource() {
        return Stream.of(
                Arguments.of("""
                        ...#..
                        ......
                        F...F.
                        L..7..
                        ......
                        ...#..
                        """.lines().toList(), "290521"),
                Arguments.of("""
                        ..........
                        .|.F..|...
                        ..|....-..
                        ...L.F-..J
                        L...#...-.
                        .....-...|
                        ..7#L..|..
                        |.........
                        ..||..-.-.
                        ..........
                        """.lines().toList(), "1853455"),
                Arguments.of("""
                        F-7
                        |#|
                        L-J
                        """.lines().toList(), "50104")
        );
    }

    public static Stream<Arguments> partTwoTestsSource() {
        return Stream.of(
                Arguments.of("""
                        F-7#F7
                        L.....
                        F..JF.
                        L..7..
                        F.....
                        L-J#LJ
                        """.lines().toList(), "662985"),
                Arguments.of("""
                        F7F-.....7
                        |||F..|L..
                        ..||FJL-..
                        ...LJF-..J
                        L..7#L..-7
                        F..JF-.F7|
                        |F7#L..|||
                        |||F...JLJ
                        ||||..---7
                        LJLJL----J
                        """.lines().toList(), "2663193")
        );
    }

}