package de.delusions.aoc.advent2026;

import de.delusions.util.Day;
import de.delusions.util.Interval;

import java.util.*;
import java.util.stream.Stream;

public class Day11 extends Day<Long> {
    public Day11() {
        super("Sprawling Warehouse", 3545L, 40L, 19499804L, 0L);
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



        /**
         * Check both current interval and the inversion if the step had been executed and keep those parts of the intervals
         * that could not have been executed for current and the ones that could have been executed for inverted
         * @param current the interval to process
         * @return a list of 0, 1 or 2 intervals, depending on how current and inversion fit with the boundary of this step
         */
        List<Interval> splitByBoundary(Interval current) {
            List<Interval> result = new ArrayList<>();
            result.add(keepNonExecutableParts(current));
            result.add(keepExecutableParts(invertInterval(current)));
            return result.stream().filter(Objects::nonNull).toList();
        }

        /**
         * Invert the current interval as if this step's change had been processed.
         * The change applies to both upper and lower end/boundary of the interval. We check the conditions of this step later.
         * @param current interval result from a previous step
         * @return new interval with boundaries as if the change of this step had taken place
         */
        Interval invertInterval(Interval current) {
            return switch (operator) {
                case '+' -> new Interval(current.getLower() - change, current.getUpper() - change);
                case '-' -> new Interval(change - current.getUpper(), change - current.getLower());
                default -> throw new IllegalStateException("You done mistake");
            };
        }


        /**
         * This takes the inverted result from this step and checks the boundary comparison for this step to
         * return an interval that contains all input numbers that would have been executed by this step
         * @param invertedResult the full inversion of an input from a previous step
         * @return a new interval containing only numbers that arriving at this step would have led to execution
         */
        Interval keepExecutableParts(Interval invertedResult) {
            Interval result;

            if (comparison == '<') {
                //if the comparison is 'lt' then we only keep the parts of the interval that are 'lt' the boundary
                if (invertedResult.getUpper() < boundary) {
                    result = invertedResult; //keep it all
                } else if (invertedResult.getLower() >= boundary) {
                    result = null; //keep nothing
                } else {
                    //the tricky part is if the boundary is somehow within the interval. The boundary must never be included:
                    result = new Interval(invertedResult.getLower(), boundary - 1);
                }
            } else {
                //if the comparison is 'gt' then we only keep the parts of the interval that are 'gt' the boundary
                if (invertedResult.getLower() > boundary) {
                    result = invertedResult; //keep it all
                } else if (invertedResult.getUpper() <= boundary) {
                    result = null; //keep nothing
                } else {
                    //the tricky part is if the boundary is somehow within the interval. The boundary must never be included:
                    result = new Interval(boundary + 1, invertedResult.getUpper());
                }
            }

            return result;
        }

        /**
         * Takes a result from a previous step and finds all the parts that would not have been executed by this step
         * @param current an input from a previous (or since we reverse engineer, later step)
         * @return a new Interval of numbers that would not have led to this step being executed
         */
        Interval keepNonExecutableParts(Interval current) {
            Interval result;
            if (comparison == '<') {
                //if the comparison is 'lt' we only keep the parts of the intervall that are above the boundary
                if (current.getLower() >= boundary) {
                    result = current; //keep all
                } else if (current.getUpper() < boundary) {
                    result = null; //keep nothing
                } else {
                    result = new Interval(boundary , current.getUpper());
                }
            } else {
                if (current.getUpper() <= boundary) {
                    result = current; //keep all
                } else if (current.getLower() > boundary) {
                    result = null; //keep nothing
                } else {
                    result = new Interval(current.getLower(), boundary);
                }
            }
            return result;
        }


        @Override
        public String toString() {
            StringBuffer sb = new StringBuffer("acc = ");
            if (comparison != 0) {
                sb.append(String.format(" acc %s %d ? ", comparison + "", boundary));
            }
            if (operator == '+') {
                sb.append(String.format(" acc + %d", change));
            } else {
                sb.append(String.format(" %d - acc", change));
            }
            if (comparison != 0) {
                sb.append(" : acc;");
            }
            return sb.toString();
        }

    }


    @Override
    public Long part0(Stream<String> input) {
        List<AccumulatorStep> accumulator = input.map(AccumulatorStep::create).toList();
        Long item = 2026L;
        for (AccumulatorStep step : accumulator) {
            item = step.execute(item);
        }
        return item;
    }

    @Override
    public Long part1(Stream<String> input) {


        //we are to find all input values that would evaluate to 2026
        Set<Interval> targets = new HashSet<>();
        targets.add(new Interval(2026L, 2026L));

        //in order to reverse engineer the accumulator to find all inputs that will evaluate to 2026L, we reverse process the list
        List<AccumulatorStep> accumulatorReverse = input.map(AccumulatorStep::create).toList().reversed();

        //the targets to check for the next "step" we reverse process
        Set<Interval> nextTargets = new HashSet<>();

        //the big loop:
        for (AccumulatorStep step : accumulatorReverse) {
            System.out.println(step + " -> " + targets.size());

            //check each interval we have determined to still produce valid results of 2026:
            for (Interval currentTarget : targets) {

                //invert the interval as if the step had been processed
                Interval inverted = step.invertInterval(currentTarget);

                //if there is no boundary check we simply add the inverted interval:
                if (step.boundary == null) {
                    nextTargets.add(inverted);
                } else {
                    //if there is a boundary check things get a little more complicated:
                    nextTargets.addAll(step.splitByBoundary(currentTarget));
                }
            }
            targets = mergeIntervals(nextTargets);
            if (isTestMode())
                System.out.println("Targets: " + targets);
            nextTargets = new HashSet<>();
        }

        System.out.println(targets.stream().sorted().toList());

        //we have identified a bunch of intervals of valid inputs, just add the lengths of the intervals to get the result:
        return targets.stream().mapToLong(Interval::length).sum();
    }


    Set<Interval> mergeIntervals(Set<Interval> nextTargets) {
        List<Interval> intervals = nextTargets.stream().sorted().toList();
        Set<Interval> result = new HashSet<>();
        for (Interval current : intervals) {
            Optional<Interval> canMerge = result.stream().filter(interval -> current.adjacent(interval) || current.overlap(interval)).findFirst();
            if (canMerge.isEmpty()) {
                result.add(current);
            } else {
                Interval merger = canMerge.get();
                result.remove(merger);
                result.add(current.union(canMerge.get()));
            }
        }
        return result;
    }

}
