package de.delusions.aoc.advent2026;

import de.delusions.util.Day;

import java.math.BigInteger;
import java.util.List;
import java.util.stream.Stream;

public class Day08 extends Day<String> {
    public Day08() {
        super("Word Pass","dceacbed","qvbdtwnjwqjdtwqv","edebcaac","");
    }


    String seed;
    int passWordStart;
    int passWordLength;

    private void configure(List<String> input){
        seed = input.get(0).substring(6);
        passWordStart = Integer.parseInt(input.get(1).substring(16));
        passWordLength = Integer.parseInt(input.get(2).substring(17));
    }


    String reverse(String reverseMe){
        return new StringBuilder(reverseMe).reverse().toString();
    }

    @Override
    public String part0(Stream<String> input) {
        configure(input.toList());
        String current = seed;
        int pass = 1;
        while(current.length()<passWordStart+passWordLength){
            String addThis = current.substring(pass - 1, 2 * pass - 1);
            current = current + reverse(addThis);
            pass++;
        }
        return current.substring(passWordStart-1,passWordLength+passWordStart-1);
    }

    @Override
    public String part1(Stream<String> input) {
        BigInteger passwordImproved = BigInteger.valueOf(100000000000000L+passWordStart);
        return "0L";
    }
}
