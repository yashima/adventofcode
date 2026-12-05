package de.delusions.aoc.advent2026;

import de.delusions.util.Day;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static de.delusions.aoc.advent2026.Day05.ButtonType.*;

/**
 * Reading the whole puzzle input is important. And really reading it and not just scanning "ah something adds
 * so it must be an 'addition' type operator" when it really is an append.
 *
 * Also I was the bad lazy not the good lazy for this: I tried programming the buttons because I was too lazy to parse them. That was bad lazy.
 * Because I only spotted my mistakes when I was able to debug the example and I had been too lazy two program both sets of buttons.
 * Parsing makes different inputs trivial. So that is good lazy.
 *
 * An additional issue was that I was finding ALL paths not shortest ones for the first part this is relevant. Second part just wants everything that
 * fits the display
 */
public class Day05 extends Day<Integer> {
    public Day05() {
        super("Rhythmic Factory", 4268, 35332647, 21013, 39895704);
    }

    //simple enum that allows me to also pretty-print the buttons again
    enum ButtonType {
        APPEND("[%d]"), MULT("[*%d]"), DIV("[/%d]"), REPLACE("[%d->%d]"), OCT("[oct]"), DIV_10("[bksp]");
        final String printPattern;

        ButtonType(String pattern) {
            this.printPattern = pattern;
        }

    }

    //each button can have at most 2 parameters and a type
    record Button(int a, int b, ButtonType type) {
        /**
         * Calculate the value after this button is pressed
         *
         * @param current current value on display
         * @return new value on display after button is pressed
         */
        int press(int current) {
            return switch (type) {
                case APPEND -> current * 10 + a; //I misread this as add and flailed around wildly
                case MULT -> current * a;
                case DIV -> current / a;
                case REPLACE -> Integer.parseInt(((Integer) current).toString().replace(Character.forDigit(a, 10), Character.forDigit(b, 10)));
                case OCT -> Integer.parseInt(Integer.toOctalString(current));
                case DIV_10 -> current / 10;
                case null, default -> throw new IllegalStateException("Unknown enum type");
            };
        }

        /**
         * Most buttons when pressed on the '0' initial value do nothing.
         *
         * @return if a button would modify a '0'
         */
        boolean isValidFirst() {return type == APPEND || (type == REPLACE && a == 0);}

        @Override
        public String toString() {
            return String.format(type.printPattern, a, b);
        }
    }

    //regex101.com ftw:
    static final Pattern BUTTON_PATTERN = Pattern.compile("\\[(\\d|(\\d)->(\\d)|\\*\\d|bksp|/\\d|oct)]", Pattern.MULTILINE);

    List<Button> buttonList = new ArrayList<>();

    @Override
    public Integer part0(Stream<String> input) {
        buttonList = parseButtonList(input.collect(Collectors.joining()));
        return findLazyPresses().stream().mapToInt(Integer::intValue).sum();
    }

    @Override
    public Integer part1(Stream<String> input) {
        buttonList = parseButtonList(input.collect(Collectors.joining()));
        return findAllNumbers().keySet().stream().mapToInt(Integer::intValue).sum();
    }

    List<Integer> findLazyPresses() {
        return findAllNumbers().entrySet().stream().filter(e -> e.getValue() <= 3).map(Map.Entry::getKey).toList();
    }

    /**
     * A very basic search algorithm that finds all possible numbers that fit the display and records the number steps needed to display them.
     *
     * @return a map of possible display numbers mapped to the number of button presses needed
     */
    Map<Integer, Integer> findAllNumbers() {
        Map<Integer, Integer> results = new HashMap<>();
        results.put(0, 0);
        PriorityQueue<Integer> opens = new PriorityQueue<>();
        opens.add(0);
        while (!opens.isEmpty()) {
            Integer current = opens.poll();
            Integer currentPresses = results.get(current);

            Set<Integer> displayNumbers = getNextDisplayNumbers(current);
            displayNumbers.forEach(displayNumber -> {
                //it is important for the first part to check if we might have found a shorter path to the same result:
                if (!results.containsKey(displayNumber) || results.get(displayNumber) > currentPresses + 1) {
                    results.put(displayNumber, currentPresses + 1);
                    opens.add(displayNumber);
                }
            });


        }
        return results;
    }

    /**
     * Calculates all the possible numbers that can be reached from the current number
     *
     * @param current current number on the display
     * @return all possible next numbers
     */
    Set<Integer> getNextDisplayNumbers(int current) {
        Set<Integer> nextDisplayNumbers = new HashSet<>();
        for (Button button : buttonList) {
            int next = button.press(current);
            if (next <= 9999) {
                nextDisplayNumbers.add(next);
            }
        }
        return nextDisplayNumbers;
    }


    /**
     * This is the method I did not want to write but ended up doing anyway and needed it for verification
     * Only when I ran the test input did I discover my big mistake with the ADD
     *
     * @param line the input line containing the buttons
     * @return a list of buttons
     */
    private List<Button> parseButtonList(String line) {
        Matcher matcher = BUTTON_PATTERN.matcher(line);
        List<Button> buttonList = new ArrayList<>();
        while (matcher.find()) {
            if (matcher.group(2) != null) {
                buttonList.add(new Button(Integer.parseInt(matcher.group(2)), Integer.parseInt(matcher.group(3)), REPLACE));
            } else {
                String match = matcher.group(1);
                Button button = switch (match.charAt(0)) {
                    case '/' -> new Button(Integer.parseInt(match.substring(1)), 0, DIV);
                    case '*' -> new Button(Integer.parseInt(match.substring(1)), 0, MULT);
                    case 'o' -> new Button(0, 0, OCT);
                    case 'b' -> new Button(0, 0, DIV_10);
                    default -> new Button(Integer.parseInt(match), 0, APPEND);
                };
                buttonList.add(button);
            }
        }
        return buttonList;
    }

}
