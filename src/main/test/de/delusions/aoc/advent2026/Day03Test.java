package de.delusions.aoc.advent2026;

import de.delusions.util.Coordinates;
import de.delusions.util.Matrix;
import lombok.extern.slf4j.Slf4j;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.testng.annotations.Test;

import java.util.List;

@Slf4j
public class Day03Test {

    static String input1= """
            .#...
            ....#
            .....
            #....
            ...#.
            """;

    static Matrix matrix = Matrix.createFromStream(input1.lines());



    @Test
    public void testIsRotatedSquare() {
        List<Coordinates> trees = matrix.findValues('#',false);
        Assertions.assertThat(trees.size()).isEqualTo(4);
        matrix.setObstacle('#');
        Day03 day = new Day03();
        day.setFoggyForest(matrix);
        day.setTrees(trees);
        Assertions.assertThat(day.isRotatedSquare(trees.get(0),trees.get(1))).isTrue();
    }
}