package solutions;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

class Day07Test {


    @ParameterizedTest
    @MethodSource("partOneTestsSource")
    public void testPartOne(List<String> inputLines, String expected) {
        // given
        Day07 day07 = new Day07(inputLines);

        // when
        String result = day07.solvePartOne();

        // then
        assertThat(result).isEqualTo(expected);
    }


    private static Stream<Arguments> partOneTestsSource() {
        return Stream.of(
                Arguments.of("""
                        A is at 10606,13707
                        B is +17,-161 from A
                        C is -91,+60 from D
                        E is at 10379,13888
                        G is +0,-0 from H
                        SHOVEL is between F and C
                        F is at 9960,13817
                        D is between E and B
                        """.lines().toList(), "10185,13797")
        );
    }

}