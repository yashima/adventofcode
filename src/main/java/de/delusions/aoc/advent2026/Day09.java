package de.delusions.aoc.advent2026;

import de.delusions.util.Coordinates;
import de.delusions.util.Day;
import de.delusions.util.Direction;
import de.delusions.util.Matrix;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Day09 extends Day<Long> {

    static final char OBSTACLE = '#';

    record Trace(Character traceCharacter, List<Direction> connectsTo, Integer msToPrint){
        boolean isOpenTowards(Coordinates candidate,Coordinates neighbor){
            return connectsTo.contains(neighbor.lookingTowards(candidate));
        }

        boolean isMatch(Set<Direction> opens){
            return opens.containsAll(connectsTo);
        }
    }

    static final List<Trace> TRACES = List.of(
            new Trace('|',List.of(Direction.north,Direction.south),2),
            new Trace('-',List.of(Direction.east,Direction.west),3),
            new Trace('F',List.of(Direction.south,Direction.east),5),
            new Trace('7',List.of(Direction.south,Direction.west),7),
            new Trace('L',List.of(Direction.north,Direction.east),11),
            new Trace('J',List.of(Direction.north,Direction.west),13)
    );

    static final Map<Character,Trace> TRACE_MAP = TRACES.stream().collect(Collectors.toMap(Trace::traceCharacter, Function.identity()));

    public Day09() {
        super("tag", 290521L,662985L,7906983895L,0L);
    }

    Matrix board;

    @Override
    public Long part0(Stream<String> input) {
        board = Matrix.createFromStream(input);
        board.setObstacle(OBSTACLE);
        board.setEmptyValue('.');
        Map<Coordinates,Trace> candidates = findCandidates();
        while(!candidates.isEmpty()){
            candidates.forEach((key, value) -> board.setValue(key, value.traceCharacter()));
            candidates = findCandidates();
        }
        //7906869737 to low
        return print(board);
    }

    static Long print(Matrix matrix){
        long printTime = 0;

        for(Trace trace: TRACES){
            List<Coordinates> valuesByTrace = matrix.findValues(trace.traceCharacter(), false);
            printTime += valuesByTrace.stream().mapToLong(c -> trace.msToPrint() * (1 + c.getY() * 1000L + c.getX())).sum();
        }
        return printTime;
    }

    Map<Coordinates,Trace> findCandidates(){
        Map<Coordinates,Trace> candidates = new HashMap<>();
        for( Coordinates candidate : board.findValues('.',false))  {
            Trace trace = findMatchingTrace(candidate);
            if(trace!=null){
                candidates.put(candidate,trace);
            }
        }
        return candidates;
    }


    boolean isOpen(Coordinates candidate, Coordinates neighbor){
        char value = (char) board.getValue(neighbor);
        Trace trace = TRACE_MAP.get(value);
        return trace!=null && trace.isOpenTowards(candidate, neighbor);
    }

    Trace findMatchingTrace(Coordinates candidate){
        //find open directions

        Set<Direction> emptyDirections = new HashSet<>();
        Set<Direction> connectingDirections = new HashSet<>();
        for (Coordinates neighbor : board.findCardinalNeighbors(candidate)){
            Direction open = candidate.lookingTowards(neighbor);
            if(board.isEmpty(neighbor)){
                emptyDirections.add(open);
            } else if(isOpen(candidate,neighbor)){
                connectingDirections.add(open);
            }
        }
        //there aren' enough forced connections, add the rest
        if(connectingDirections.size()<2){
            connectingDirections.addAll(emptyDirections);
        }
        //there's too much choice, we can't tell yet
        if(connectingDirections.size()!=2){
            return null;
        }
        return TRACES.stream().filter( t -> t.isMatch(connectingDirections)).findFirst().orElseThrow();
    }

    @Override
    public Long part1(Stream<String> input) {
        //continue with previous input
        return 0L;
    }
}
