package de.delusions.aoc.advent2026;

import de.delusions.util.Day;

import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Day04 extends Day<Integer> {

    public Day04() {
        super("", 16,8029,16,972);
    }

    @Override
    public Integer part0(Stream<String> input) {
        return input.mapToInt(this::minPatternLength).sum();
    }

    @Override
    public Integer part1(Stream<String> input) {
        String collect = input.collect(Collectors.joining());
        return minPatternLength(collect);
    }

    /**
     * Try pattern lengths starting from 1 to max string length (input strings are short) until you find one that produces no collision
     * @param barcode the barcode to test
     * @return the minimal patternlength that produces no collisions
     */
    int minPatternLength(String barcode){
        int patternLength=1;
        while(patternLength<barcode.length()){
            if(hasNoCollisions(barcode,patternLength)){
                //System.out.println(barcode +" -> " +barcode.substring(0,patternLength));
                break;
            }
            patternLength++;//make sure that the last ditch has the full length of the barcode
        }
        return patternLength;
    }

    /**
     * Checks if the given patternlength could produce a barcode of the desired length: modulo must be zero.
     * @return true if patternlength is a factor of the barcode.length, false if not
     */
    boolean isFit(String barcode,int patternLength){
        return barcode.length() % patternLength == 0;
    }

    /**
     * Check for collisions between repeating patterns by moving through the string and storing any non "wild"
     * Collisions are detected by storing each non-wild at the modulo of patternlength position
     * and if there was a previous occurrence of a different non-wild in that position there is a collision and the pattern length is invalid.
     * @param barcode to check, remember ? are wild
     * @param patternLength the length of pattern to check
     * @return true if no collision was found, false at the first collision found
     */
    boolean hasNoCollisions(String barcode,int patternLength){
        char[] pattern = new char[patternLength];
        for(int i=0;i<barcode.length();i++){
            char current = barcode.charAt(i);
            if(current!= '?'){ //not a wild
                int position = i % patternLength;
                if(pattern[position]==0 || pattern[position]==current){
                    pattern[position]=current;
                } else {
                    //pattern was neither empty nor equal to the current character
                    return false;
                }
            }
        }
        return true;
    }


}
