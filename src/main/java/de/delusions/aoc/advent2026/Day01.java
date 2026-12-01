package de.delusions.aoc.advent2026;


import de.delusions.util.Day;
import lombok.extern.slf4j.Slf4j;

import java.util.*;
import java.util.stream.Stream;


public class Day01 extends Day<Integer> {
    public Day01() {
        super("Dusty Shed", 186276,193050,59343240,305154080);
    }

    @Override
    public Integer part0(Stream<String> input) {
        return multiplyFirstThreeValues(getSortedEntries(input).reversed());
    }

    private static int multiplyFirstThreeValues(List<Map.Entry<String, Integer>> entries) {
        return getParseInt(entries, 0) * getParseInt(entries, 1) * getParseInt(entries, 2);
    }

    private static List<Map.Entry<String, Integer>> getSortedEntries(Stream<String> input) {
        Map<String,Integer> map = new HashMap<>();
        input.forEach(i -> map.compute(i, (k, v)-> v==null?1:v+1));
        List<Map.Entry<String, Integer>> entries = map.entrySet().stream().sorted(Map.Entry.comparingByValue()).toList();
        return entries;
    }

    private static int getParseInt(List<Map.Entry<String, Integer>> entries, int index) {
        return Integer.parseInt(entries.get(index).getKey());
    }

    @Override
    public Integer part1(Stream<String> input) {
        return multiplyFirstThreeValues(getSortedEntries(input));
    }
}
