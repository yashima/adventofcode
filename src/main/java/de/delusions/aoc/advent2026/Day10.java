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
        super("Icy Expanse", 48384L, 0L, 46953553920L, 0L);
    }

    static final char OBSTACLE = '#';
    static final char EMPTY = '.';
    static final char ROBOT = '@';
    static final char SHELTER = 'S';


    @Override
    public Long part0(Stream<String> input) {
        Matrix world = createTheWorldMap(input);
        List<List<Coordinates>> robotsByRegion = groupRobotsByRegion(world);

        //Oh noes, I have 2 loops! IDE complains O(n²) -> for very small n we really don't care.
        long worldResult = 1;
        for (List<Coordinates> region : robotsByRegion) {
            long regionResult = 0;
            for (Coordinates robot : region) {
                long path = findPath(robot, 0, world, new HashSet<>());
                regionResult += path;
            }
            worldResult = worldResult * regionResult;
        }

        return worldResult;
    }


    @Override
    public Long part1(Stream<String> input) {
        Matrix world = createTheWorldMap(input);
        List<List<Coordinates>> robotsByRegion = groupRobotsByRegion(world);
        long worldResult = 1;
        for (List<Coordinates> region : robotsByRegion) {
            long regionResult = findPath(region,0, world ,new HashSet<>());
            worldResult = worldResult * regionResult;
        }
        return worldResult;
    }


    /**
     * Finds the path to the SHELTER recursively using DFS for a single robot
     *
     * @param coordinates the current coordinates
     * @param steps       the steps we have taken to make tracking easier
     * @param map         the map we're on
     * @param visited     places, we have been
     * @return the result or -1 if we messed up
     */
    long findPath(Coordinates coordinates, int steps, Matrix map, Set<Coordinates> visited) {
        if (!visited.add(coordinates)) { return -1; }
        //time to stop:
        if (map.getValue(coordinates) == SHELTER) { return steps; }

        for (Coordinates neighbor : map.findCardinalNeighbors(coordinates)) {
            if (!visited.contains(neighbor) && !map.isObstacle(neighbor)) {
                //the recursion:
                long result = findPath(neighbor, steps + 1, map, visited);
                if (result != -1) return result;
            }
        }
        return -1;
    }

    //TODO: consider how to map visited coordinates and how to track that at least one robot can move in a given direction?
    //the stupid problem obviously wants the SHORTEST path. So we might end up dijkstra-ing this thing
    long findPath(List<Coordinates> robots, int steps, Matrix map,Set<Coordinates> visited){
        //remove robots that have reached their shelter:
        robots = robots.stream().filter( Predicate.not( robot -> map.getValue(robot)==SHELTER)).toList();

        //all robots are safe
        if(robots.isEmpty()){
            return steps;
        }

        visited.addAll(robots);

        for(Direction dir : Direction.cardinals()){
            List<Coordinates> nexts = robots.stream().map( r -> makeValidRobotMove(r,dir,map)).toList();
            boolean newMove = false;
            for(Coordinates next : nexts){
                if(!visited.contains(next)){
                    visited.add(next);
                    newMove = true;
                }
            }
            if(newMove) {
                long result = findPath(nexts, steps + 1, map, visited);
                if (result != -1) return result;
            }
        }
        return -1;
    }

    Coordinates makeValidRobotMove(Coordinates robot,Direction dir,Matrix map){
        Coordinates target = robot.moveTo(dir);
        return map.isObstacle(target) ? robot : target;
    }

    /**
     * Gets a map of the robots grouped by their X coordinate (in each region in my input they start on the same X coordinate)
     * -> X are lines in my matrices.
     *
     * @param world the world map to find the robots in
     * @return a list of regions, each containing the region's robots.
     */
    private List<List<Coordinates>> groupRobotsByRegion(Matrix world) {
        List<Coordinates> robots = world.findValues(ROBOT, false);
        Map<Integer, List<Coordinates>> robotsByRegion = new HashMap<>();
        for (Coordinates robot : robots) {
            robotsByRegion.putIfAbsent(robot.getX(), new ArrayList<>());
            robotsByRegion.get(robot.getX()).add(robot);
            world.setValue(robot, EMPTY);
        }
        return new ArrayList<>(robotsByRegion.values());
    }

    /**
     * Normalizes the input then creates the world matrix from the input, sets the OBSTACLE and EMPTY flags
     *
     * @param input the puzzleinput as a line by line stream
     * @return the normalized matrix containing all the regions in one big worldmap
     */
    private Matrix createTheWorldMap(Stream<String> input) {
        List<String> list = input.filter(Predicate.not(String::isBlank)).toList();
        final int length = list.stream().max(Comparator.comparingInt(String::length)).orElseThrow().length();
        Matrix world = Matrix.createFromStream(list.stream().map(l -> normalize(l, OBSTACLE, length)));
        world.setObstacle(OBSTACLE);
        world.setEmptyValue(EMPTY);
        return world;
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
}
