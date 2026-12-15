package de.delusions.aoc.advent2026;

import de.delusions.util.Day;

import java.util.List;
import java.util.stream.Stream;

public class Day11 extends Day<Long> {
    public Day11() {
        super("Sprawling Warehouse", 3545L, 19499804L, 0L, 0L);
    }

    record AccumulatorStep(Long change, char operator, Long boundary, char comparison) {
        static AccumulatorStep create(String line) {
            String[] parts = line.split(" ");
            char operator = line.indexOf('+') > -1 ? '+' : '-';
            char comparison = 0;
            Long boundary = null;
            Long change = operator == '+' ? Long.parseLong(parts[4]) : Long.parseLong(parts[2]);
            if (parts.length > 5) {
                comparison = parts[7].charAt(0);
                boundary = Long.parseLong(parts[8]);
            }
            return new AccumulatorStep(change, operator, boundary, comparison);
        }

        boolean isExecutable(Long current) {
            return switch (comparison) {
                case '<' -> current < boundary;
                case '>' -> current > boundary;
                default -> true;
            };
        }

        Long execute(Long current) {
            return !isExecutable(current) ? current : switch (operator) {
                case '+' -> current + change;
                case '-' -> change - current;
                default -> throw new IllegalStateException("You done mistake");
            };
        }

        boolean isRevertExecutable(Long current) {
            return true;
        }

        Long revertExecute(Long current) {
            return switch (operator) {
                case '+' -> current - change;
                case '-' -> change + current;
                default -> throw new IllegalStateException("You done mistake");
            };
        }

        @Override
        public String toString() {
            StringBuffer sb =  new StringBuffer("acc = ");
            if(comparison!=0){
                sb.append(String.format(" acc %s %d ? ",comparison+"",boundary));
            }
            if(operator=='+'){
                sb.append(String.format(" acc + %d",change));
            } else {
                sb.append(String.format(" %d - acc",change));
            }
            if(comparison!=0){
                sb.append(" : acc;");
            }
            return sb.toString();
        }

    }


    @Override
    public Long part0(Stream<String> input) {
        List<AccumulatorStep> accumulator = input.map(AccumulatorStep::create).toList();
        Long item = 411L;
        for (AccumulatorStep step : accumulator) {
            if(isTestMode()){
                System.out.println(item + " -> (" + step.isExecutable(item) +") "+ step);
            }
            item = step.execute(item);
        }
        return item;
    }

    @Override
    public Long part1(Stream<String> input) {
        List<AccumulatorStep> accumulator = input.map(AccumulatorStep::create).toList().reversed();

        int acc = 412;
        acc = acc < 460 ? acc + 48 : acc;
        acc = 1538 - acc;
        acc = acc > 1055 ? 2109 - acc : acc ;
        acc = acc + 513;
        acc = acc > 1554 ? acc + -8 : acc;
        acc = 3937 - acc;
        acc = acc > 2385 ? 4773 - acc : acc;
        acc = acc > 2380 ? acc + 1 : acc;
        acc = acc < 2382 ? 4765 - acc : acc;
        acc = acc < 2384 ? acc + -1 : acc;
        acc = acc < 2385 ? 4769 - acc : acc;
        acc = acc + -359;
        System.out.println(acc);
        return 0L;
    }
}
