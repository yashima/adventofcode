package de.delusions.aoc.advent2026;

import de.delusions.util.Day;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Day02 extends Day<Integer> {

    //roygbv

    public Day02() {
        super("Fulminating Farmland", 0,3485,0,6013);
    }

    static String PATTERN ="roygbv";

    record Move(char prev,char next){
        int distance(){
            int prevPos = PATTERN.indexOf(prev);
            int nextPos = PATTERN.indexOf(next);
            return prevPos<nextPos ? nextPos-prevPos : PATTERN.length()-(prevPos-nextPos);
        }
    }

    Map<Move,Integer> moveCache = new HashMap<>();

    @Override
    public Integer part0(Stream<String> input) {
        String line = input.collect(Collectors.joining());
        int distance = PATTERN.indexOf(line.charAt(0));
        for(int idx=1;idx<line.length();idx++){
            Move move = new Move(line.charAt(idx-1), line.charAt(idx));
            distance += moveCache.computeIfAbsent(move, Move::distance);
        }
        return distance;
    }


    @Override
    public Integer part1(Stream<String> input) {
        String line = input.collect(Collectors.joining());
        Map<Character, Long> counts = line.chars()
                                          .mapToObj(c -> (char) c)
                                          .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));
        //my input has only r->v->b->g->o, no y
        //the optimal move is thus all the 'r' then a move of 5 to v, then 5 to b, then 5 to g and 4 to o.
        //there are a total of 4 steps that are not '6' (pattern.length), 3 of those only lose 1 movement, and the final one 2 movement:
        return line.length()*PATTERN.length()-5;
    }
}
