package de.delusions.aoc.advent2026;

import de.delusions.util.Interval;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@Slf4j
public class Day11Test {

    Day11 clazzUnderTest = new Day11();

    @Test
    void testKeepNonExecKeepAll(){
        Interval interval = new Interval(1L,4L);
        Day11.AccumulatorStep step = new Day11.AccumulatorStep(2L,'+',5L,'>');
        Interval nonExec = step.keepNonExecutableParts(interval);
        assertThat(nonExec).isNotNull();
        assertThat(nonExec).isEqualTo(interval);

    }

    @Test
    void testKeepNonExecKeepNone(){
        Interval interval = new Interval(1L,4L);
        Day11.AccumulatorStep step = new Day11.AccumulatorStep(2L,'+',5L,'<');
        Interval nonExec = step.keepNonExecutableParts(interval);
        assertThat(nonExec).isNull();
    }

    @Test
    void testKeepNonExecLowerHalf(){
        Interval interval = new Interval(1L,4L);
        Day11.AccumulatorStep step = new Day11.AccumulatorStep(2L,'+',3L,'>');
        Interval nonExec = step.keepNonExecutableParts(interval);
        assertThat(nonExec).isNotNull();
        assertThat(nonExec).isEqualTo(new Interval(1L,3L));
    }

    @Test
    void testKeepNonExecUpperHalf(){
        Interval interval = new Interval(1L,4L);
        Day11.AccumulatorStep step = new Day11.AccumulatorStep(2L,'+',3L,'<');
        Interval nonExec = step.keepNonExecutableParts(interval);
        assertThat(nonExec).isNotNull();
        assertThat(nonExec).isEqualTo(new Interval(3L,4L));
    }

    @Test
    void testFirstActualAccStep(){
        Interval interval = new Interval(1667l,1667l);
        Day11.AccumulatorStep step = new Day11.AccumulatorStep(4769l,'-',2385l,'<');
        Interval inverted = step.invertInterval(interval);
        assertThat(inverted).isEqualTo(new Interval(3102l,3102l));
        Interval executableParts = step.keepExecutableParts(inverted);
        assertThat(executableParts).isNull();

        Interval notExecutableParts = step.keepNonExecutableParts(interval);
//        assertThat(notExecutableParts).isNotNull();
//        assertThat(notExecutableParts).isEqualTo(interval);
    }

    @Test
    void testMergingIntervals(){
        Interval a = new Interval(1,2);
        Interval b = new Interval(3,4);
        Interval c = new Interval(4,5);
        assertThat(a.adjacent(b)).isTrue();
        assertThat(b.adjacent(a)).isTrue();
        assertThat(c.adjacent(a)).isFalse();
        assertThat(a.union(b)).isEqualTo(new Interval(1,4));
        assertThat(c.union(b)).isEqualTo(new Interval(3,5));
    }
}