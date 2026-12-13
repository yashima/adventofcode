package de.delusions.aoc.advent2026;

import de.delusions.util.Coordinates;
import de.delusions.util.Day;
import de.delusions.util.Direction;
import de.delusions.util.Matrix;

import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Stream;

public class Day10 extends Day<Long> {
    public Day10() {
        super("tag", 48384L, 0L, 0L, 0L);
    }

    static final char OBSTACLE = '#';
    static final char EMPTY = '.';
    static final char ROBOT = '@';
    static final char SHELTER = 'S';


    @Override
    public Long part0(Stream<String> input) {
        List<String> list = input.filter(Predicate.not(String::isBlank)).toList();
        final int length = list.stream().max(Comparator.comparingInt(String::length)).orElseThrow().length();
        Matrix world = Matrix.createFromStream(list.stream().map(l -> normalize(l, OBSTACLE, length)));
        world.setObstacle(OBSTACLE);
        world.setEmptyValue(EMPTY);
        List<Coordinates> robots = world.findValues(ROBOT, false);
        Map<Integer, List<Coordinates>> robotsByRegion = new HashMap<>();
        for (Coordinates robot : robots) {
            robotsByRegion.putIfAbsent(robot.getX(), new ArrayList<>());
            robotsByRegion.get(robot.getX()).add(robot);
            world.setValue(robot, EMPTY);
        }

        long worldResult = 1;
        for (List<Coordinates> region : robotsByRegion.values()) {
            long regionResult = 0;
            for (Coordinates robot : region) {
                long path = findPath(robot, 0, world, new HashSet<>());
                System.out.println(robot + " -> " + path);
                regionResult += path;
            }
            worldResult = worldResult * regionResult;
        }

        return worldResult;
    }

    long findPath(Coordinates coordinates, int steps, Matrix map, Set<Coordinates> visited) {
        if (!visited.add(coordinates)) {return -1;}
        if (map.getValue(coordinates) == SHELTER) {return steps;}

        for (Coordinates neighbor : map.findCardinalNeighbors(coordinates)) {
            if (!visited.contains(neighbor) && !map.isObstacle(neighbor)) {
                long result = findPath(neighbor, steps + 1, map, visited);
                if (result != -1) return result;
            }
        }

        return -1;
    }


    /**
     * Fills up a line with the given character to allow lines to be same length
     *
     * @param line            the line to normalize
     * @param bufferCharacter the character to append to the lin
     * @param length          the length that is needed
     * @return a line of the desired length filled up with the bufferCharacter
     */
    String normalize(String line, char bufferCharacter, int length) {
        StringBuilder result = new StringBuilder(line);
        while (result.length() < length) {
            result.append(bufferCharacter);
        }
        return result.toString();
    }

    @Override
    public Long part1(Stream<String> input) {
        return 0L;
    }
}
