package de.delusions.aoc.advent2026;

import de.delusions.algorithms.Dijkstra;
import de.delusions.algorithms.Pathable;
import de.delusions.util.Coordinates;
import de.delusions.util.Day;
import de.delusions.util.Direction;
import de.delusions.util.Matrix;

import java.util.*;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Day09 extends Day<Long> {

    static final char OBSTACLE = '#';

    record Trace(Character traceCharacter, List<Direction> connectsTo, Integer msToPrint) {
        boolean isOpenTowards(Coordinates candidate, Coordinates neighbor) {
            return connectsTo.contains(neighbor.lookingTowards(candidate));
        }

        boolean isMatch(Direction direction) {return connectsTo.contains(direction);}

        boolean isMatch(Direction direction1, Direction direction2) {
            return isMatch(direction1) && isMatch(direction2);
        }

        Direction getOther(Direction direction) {
            return connectsTo.getFirst() == direction ? connectsTo.getLast() : connectsTo.getFirst();
        }

        long print(Coordinates position) {
            return msToPrint() * (1 + position.getY() * 1000L + position.getX());
        }

        long print(List<Coordinates> positions) {
            return positions.stream().mapToLong(this::print).sum();
        }

        static final List<Trace> TRACES = List.of(
                new Trace('|', List.of(Direction.north, Direction.south), 2),
                new Trace('-', List.of(Direction.east, Direction.west), 3),
                new Trace('F', List.of(Direction.south, Direction.east), 5),
                new Trace('7', List.of(Direction.south, Direction.west), 7),
                new Trace('L', List.of(Direction.north, Direction.east), 11),
                new Trace('J', List.of(Direction.north, Direction.west), 13)
        );

        static final Map<Character, Trace> TRACE_MAP = TRACES.stream().collect(Collectors.toMap(Trace::traceCharacter, Function.identity()));

        /**
         * Return the trace that matches the given value from the board for that position
         *
         * @param position the position to check
         * @param board    the board where the position is checked
         * @return null if it is empty, or a Trace that fits the value of the position on the board
         */
        static Trace getTraceForPosition(Coordinates position, Matrix board) {
            return !board.isInTheMatrix(position) || board.isEmpty(position) ? null : TRACE_MAP.get((char) board.getValue(position));
        }

        public static Trace getTracesByDirections(Direction opposite, Direction outDirection) {
            return TRACES.stream().filter( t -> t.connectsTo().contains(opposite) && t.connectsTo().contains(outDirection)).findFirst().orElseThrow();
        }

        static List<Trace> getTracesByDirection(Direction direction) {
            return TRACES.stream().filter(t -> t.isMatch(direction)).toList();
        }


    }


    public Day09() {
        super("tag", 290521L, 2663193L, 7906983895L, 0L);
    }

    Matrix board;

    @Override
    public Long part0(Stream<String> input) {
        //setup the board:
        board = Matrix.createFromStream(input);
        board.setObstacle(OBSTACLE);
        board.setEmptyValue('.');
        //fill in all positions that can be trivially determined:
        Map<Coordinates, Trace> candidates = findCandidates();
        while (!candidates.isEmpty()) {
            candidates.forEach((key, value) -> board.setValue(key, value.traceCharacter()));
            candidates = findCandidates();
        }
        //calculate print time:
        return Trace.TRACES.stream().mapToLong(t -> t.print(board.findValues(t.traceCharacter(), false))).sum();
    }

    @Override
    public Long part1(Stream<String> input) {
        //continue with previous input as some values have been filled in already, which shortens the search
        board = Matrix.createFromStream(input);
        board.setObstacle(OBSTACLE);
        board.setEmptyValue('.');
        //fill in all positions that can be trivially determined:
        Map<Coordinates, Trace> candidates = findCandidates();
        while (!candidates.isEmpty()) {
            candidates.forEach((key, value) -> board.setValue(key, value.traceCharacter()));
            candidates = findCandidates();
        }
        Dijkstra<TracePath, Matrix> pathFinder = new Dijkstra<>(createStart());
        TracePath bestPath = pathFinder.findBestPath(board);
        System.out.println(LONGEST_PATH_FOUND);
        return bestPath == null ? 0L : bestPath.print();
    }

    /**
     * Finds all coordinates that have a single matching trace for the position and can be "filled" easily.
     *
     * @return the pairs of coordinates and traces
     */
    Map<Coordinates, Trace> findCandidates() {
        Map<Coordinates, Trace> candidates = new HashMap<>();
        for (Coordinates candidate : board.findValues('.', false)) {
            List<Trace> matchingTraces = findMatchingTrace(candidate, board);
            Trace trace = matchingTraces == null ? null : matchingTraces.getFirst();
            if (trace != null) {
                candidates.put(candidate, trace);
            }
        }
        return candidates;
    }

    /**
     * Tells, if a neighboring coordinate can connect to this one because it is either empty or has an open in the direction of the candidate
     *
     * @param candidate the coordinate being checked for matches
     * @param neighbor  an orthogonal neighbor of the candidate
     * @return true if the neighbor has no trace set or it is open in direction of the candidate f.e. '-' is open to eastern and western candidates
     */
    static boolean isOpen(Coordinates candidate, Coordinates neighbor, Matrix board) {
        Trace trace = Trace.getTraceForPosition(neighbor, board);
        return trace != null && trace.isOpenTowards(candidate, neighbor);
    }

    /**
     * Returns the single matching trace for the given position
     *
     * @param candidate
     * @return
     */
    static List<Trace> findMatchingTrace(Coordinates candidate, Matrix matrix) {
        //find open directions

        Set<Direction> emptyDirections = new HashSet<>();
        List<Direction> connectingDirections = new ArrayList<>();
        for (Coordinates neighbor : matrix.findCardinalNeighbors(candidate)) {
            Direction open = candidate.lookingTowards(neighbor);
            if (matrix.isEmpty(neighbor)) {
                emptyDirections.add(open);
            } else if (isOpen(candidate, neighbor, matrix)) {
                connectingDirections.add(open);
            }
        }
        //there aren' enough forced connections, add the rest
        if (connectingDirections.size() < 2) {
            connectingDirections.addAll(emptyDirections);
        }
        //there's too much choice, we can't tell yet
        if (connectingDirections.size() != 2) {
            return null;
        }
        return Trace.TRACES.stream().filter(t -> t.isMatch(connectingDirections.getFirst(), connectingDirections.get(1))).toList();
    }

    static final Coordinates START = new Coordinates(0, 0);

    /**
     * Creates the starting point for the search from the 0,0 coordinates, the trace set on the board at those coordinates
     * and the size of the board minus the obstacles to retrieve only a path that has full length.
     *
     * @return a TracePath for the search to start
     */
    TracePath createStart() {
        //the size of the board minus number of obstalces is the length of the path we are looking for:
        int neededPathLength = board.size() - board.findValues(OBSTACLE, false).size();
        //get the starting trace:
        Trace startingTrace = Trace.TRACE_MAP.get((char) board.getValue(START));
        return new TracePath(START, Direction.south, startingTrace, 1, neededPathLength, null);
    }

    /**
     * The record for the pathing algorithm for part 2
     *
     * @param position     the current position
     * @param facing       the direction in which we are taking the next step according to the trace
     * @param trace        the trace that is already placed or that can still be placed
     * @param distance     the current length of the path so we need less recursion
     * @param goalDistance the length of the path that is needed
     * @param parent       the previous step on the path
     */
    record TracePath(Coordinates position, Direction facing, Trace trace, Integer distance, Integer goalDistance,
                     TracePath parent) implements Pathable<TracePath, Integer, Matrix> {
        @Override
        public List<TracePath> getNeighbors(Matrix theMap) {
            Coordinates nextPosition = position.moveTo(facing);
            List<TracePath> next = new ArrayList<>();
            if (!theMap.isInTheMatrix(nextPosition) || theMap.isObstacle(nextPosition) || isOnPath(nextPosition)) {
              //we are not good at filtering obstacles early on it seems or something else
            } else if (!theMap.isEmpty(nextPosition)) {
                //it is already 'set' only a single choice then:
                next.add(createNext(nextPosition, Trace.getTraceForPosition(nextPosition, theMap)));
            } else {
                //only includes stuff IN the matrix and not already pathed:
                List<Coordinates> neighbors = theMap.findCardinalNeighbors(nextPosition).stream().filter(Predicate.not(this::isOnPath)).toList();
                List<Coordinates> validNeighbors = new ArrayList<>();
                for(Coordinates neighbor : neighbors){
                    //currently we are looking for some already filled position and if it "points" towards us
                    Trace neighborTrace = Trace.getTraceForPosition(neighbor, theMap);
                    if(neighborTrace!=null && neighborTrace.isMatch(neighbor.lookingTowards(nextPosition))) {
                        validNeighbors.add(neighbor);
                    }
                }
                if(validNeighbors.isEmpty()){
                    //find all empty neighbors and connect them.
                    validNeighbors.addAll(neighbors.stream()
                                                   .filter( n -> !isOnPath(n))
                                                   .filter( theMap::isEmpty)
                                                   .toList());
                }
                for(Coordinates neighbor : validNeighbors){
                    Direction outDirection = nextPosition.lookingTowards(neighbor);
                    Trace traceCandidate = Trace.getTracesByDirections(facing.opposite(),outDirection);
                    next.add(createNext(nextPosition,traceCandidate));
                }
            }
            return next;
        }

        /**
         * Create a next step on the path from the nextPosition (as determined from the path) and the trace we are trying. Each trace Candidate fixes the next step in place.
         * The choices are between traces not between positions!!!
         *
         * @param nextPosition   the position we derive from the facing of the previous step
         * @param traceCandidate a trace that can be put into this position as per its preset openings
         * @return one of possibly several traces for the given position
         */
        TracePath createNext(Coordinates nextPosition, Trace traceCandidate) {
            LONGEST_PATH_FOUND = Math.max(LONGEST_PATH_FOUND, distance() + 1);
            return new TracePath(nextPosition, getOut(traceCandidate), traceCandidate, distance() + 1, goalDistance(), this);
        }

        /**
         * Determine the direction the next step is facing by using the direction we were currently facing. Each trace has 2 connections
         * figure out which one is connected to the path already, use the other
         *
         * @param traceAtPosition the trace we're using for this one,
         * @return the direction of the trace that is not connected to the path
         */
        Direction getOut(Trace traceAtPosition) {
            return traceAtPosition == null ? null : traceAtPosition.connectsTo()
                                                                   .stream()
                                                                   .filter(Predicate.not(d -> d == facing.opposite()))
                                                                   .findFirst()
                                                                   .orElseThrow();
        }

        /**
         * Checks recursively if the given position is already on the path. Until either the position is found or we have reached the start (parent==null)
         *
         * @param candidate the position to check
         * @return true if the position was found on the path
         */
        boolean isOnPath(Coordinates candidate) {
            return parent != null && (position.equals(candidate) || (parent().position().equals(candidate) || parent.isOnPath(candidate)));
        }

        /**
         * The path is complete when all the empty spots in the board have been filled and we have looped back to START
         */
        @Override
        public boolean goal(Matrix theMap) {
            //loop && no more empty spots in the matrix -> path length guarantees the latter
            return  distance()>=(goalDistance());
        }

        /**
         * This implementation uses a recursive parent for previous.
         *
         * @return
         */
        @Override
        public TracePath previous() {
            return parent();
        }

        /**
         * Since are not using shortest path this is largely irrelevant in this implementation
         *
         * @param tracePath the object to be compared.
         * @return
         */
        @Override
        public int compareTo(TracePath tracePath) {
            if (this.distance().equals(tracePath.distance())) {return 0;}
            return this.distance() < tracePath.distance() ? -1 : 1;
        }

        /**
         * The path needs to be able to print itself onto the board.
         *
         * @return the total printing cost of the path. Minus START. If this ends
         * up being slightly off, consider START-> is it really on the path twice?
         */
        public long print() {
            //don't we love some recursion? Hope it stacks:
            if (parent == null) {
                //since our path is going to include START twice we can start the sum with 0
                return 0L;
            }
            return trace.print(position()) + parent().print();
        }

        public String toString() {
            return trace().traceCharacter + (parent == null ? "" : parent().toString());
        }
    }

    static int LONGEST_PATH_FOUND = 0;
}
