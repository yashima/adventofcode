package de.delusions.aoc.advent2026;

import de.delusions.util.Coordinates;
import de.delusions.util.Day;

import java.util.*;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.regex.MatchResult;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Most of this one is parsing the input into a format that can be easily evaluated.
 * The three different rule types could have been matched in a single regex for parsing but that would still have made for complex
 * group matching. So I decided to make do with different regex.
 *
 * The actual evaluation loop is pretty easy. I decided to go with the "finish several evals at once before finding new candidates"
 * optimization even though I assume that my fix in the canEval() ethod of the Rule is the true MVP. Obviously only rules "canEval"
 * that have not been added  to the knownCoordinates map or else we'll be looping around the first set forever.
 */
public class Day07 extends Day<String> {

    //some regexes for parsing
    final static Pattern FROM = Pattern.compile("((\\+?-?\\d+),(\\+?-?\\d+)) from ([A-Z]+)");
    final static Pattern BETWEEN = Pattern.compile("between ([A-Z]+) and ([A-Z]+)");
    final static Pattern RULE_PATTERN = Pattern.compile("([A-Z]+) is (.*)");
    public static final String SHOVEL = "SHOVEL";

    /**
     * Helps store the type of rule, so it doesn't have to be calculated again
     */
    enum RuleType { FROM, AT, BETWEEN, PSEUDO };

    static Set<String> RULES_CACHE = new HashSet<>();

    record Rule(String id,RuleType type, String rule,Coordinates coordinates,String... refs){

        /**
         * This is the method that does all the heavy lifting here. It parses a rule from a line from the input and
         * figures out the rule id, the referenced rules and possible coordinate values
         * @param line the line to parse
         * @return a fully fleshed out rule with all necessary information for further processing by the elves.
         */
        static Rule create(String line){
            Matcher matcher = RULE_PATTERN.matcher(line);
            if(matcher.matches()) {
                MatchResult matchResult = matcher.toMatchResult();
                String id = matchResult.group(1);
                String rule = matcher.group(2);
                String[] refs = {};
                RuleType type = null;
                Coordinates coordinates = null;
                matcher = BETWEEN.matcher(rule);
                if(matcher.matches()){
                    type = RuleType.BETWEEN;
                    refs = new String[]{ matcher.group(1),matcher.group(2) };
                }
                matcher = FROM.matcher(rule);
                if(matcher.matches()){
                    type = RuleType.FROM;
                    refs = new String[]{matcher.group(4)};
                    coordinates = new Coordinates(Integer.parseInt(matcher.group(2)),Integer.parseInt(matcher.group(3)));
                }
                if(rule.startsWith("at")){
                    type = RuleType.AT;
                    String[] split = rule.substring(3).split(",");
                    coordinates = new Coordinates(Integer.parseInt(split[0]), Integer.parseInt(split[1]));
                }
                RULES_CACHE.add(id);
                for(String ref : refs){
                    RULES_CACHE.add(ref);
                }
                return new Rule(id,type, rule,coordinates,refs);
            } else {
                throw new IllegalStateException("Failed to recognize rule");
            }
        }

        /**
         * True if all the rules referenced by this one have already been evaluated and this rule has not.
         * @param keys the keys of all rules that have been evaluated
         * @return true if this rule can be evaluated now
         */
        boolean canEval(Set<String> keys){
            return !keys.contains(id()) && ( refs==null || Arrays.stream(refs).allMatch(keys::contains));
        }

        /**
         * Evaluate a rule. Each rule works a little different but none is too complicated to need more than a little switch
         * @param refCoordinates the coordinates for the referenced rules, see {@link #findRefCoordinates(Map)}
         * @return coordinates calculated from the coordinates of the referenced rules
         */
        Coordinates eval(Coordinates... refCoordinates){
            return switch(type) {
                case AT -> coordinates();
                case BETWEEN -> getBetween(refCoordinates[0],refCoordinates[1]);
                case FROM -> refCoordinates[0].add(coordinates());
                case PSEUDO -> getPseudo(refCoordinates);
            };
        }

        /**
         * Very straightforward calculation. Just how you figure out the halfway point between two numbers, just twice.
         * I admit I had to ask claude how to do this, because I was too lazy to google for it and to tired to actually realize it was this simple.
         * @param refCoordinate one end of the line
         * @param refCoordinate1 the other end of the line
         * @return the halfway point
         */
        private Coordinates getBetween(Coordinates refCoordinate, Coordinates refCoordinate1) {
            int mx = (refCoordinate.getX() + refCoordinate1.getX()) / 2;
            int my = (refCoordinate.getY() + refCoordinate1.getY()) / 2;
            return new Coordinates(mx,my);
        }

        /**
         * For part two try to evaluate the pseudo rules just like normal rules.
         * @param refCoordinates the refs for this pseudo rule
         * @return the coordinates where this pseudo rule is placed
         */
        private Coordinates getPseudo(Coordinates... refCoordinates){
            //case 1: one ref then we have a distance and can just use add or minus?
            if(refCoordinates.length==1){
                return coordinates().subtract(refCoordinates[0]);
            } else if(refCoordinates.length==2) {
                int mx = refCoordinates[0].getX()*2 - refCoordinates[1].getX();
                int my = refCoordinates[0].getY()*2 - refCoordinates[1].getY();
                return new Coordinates(mx,my);
            }
            throw new IllegalStateException("We do not have Pseudorules for the 'at' type");
        }


        /**
         * Figure out the coordinates for the rules referenced by this one.
         * @param knownCoordinates all known coordinates
         * @return an array containing as many coordinates as needed for evaluation
         */
        Coordinates[] findRefCoordinates(Map<String,Coordinates> knownCoordinates){
            return Arrays.stream(refs).map(knownCoordinates::get).toArray(Coordinates[]::new);
        }
    }

    public Day07() {
        super("Lava Flows", "10185,13797","","13048,18671","");
    }


    @Override
    public String part0(Stream<String> input) {
        Coordinates shovel = getCoordinatesForRule(SHOVEL, input.map(Rule::create).toList());
        return String.format("%d,%d", shovel.getX(),shovel.getY());
    }


    @Override
    public String part1(Stream<String> input) {

        RULES_CACHE.clear();
        List<Rule> rules = new ArrayList<>(input.map(Rule::create).toList());

        rules.addAll(createPseudoRules(rules));

        Coordinates xCoords = getCoordinatesForRule("X",rules);
        return xCoords==null ? "" : String.format("%d,%d", xCoords.getX(),xCoords.getY());
    }

    private static List<Rule> createPseudoRules(List<Rule> rules) {
        Set<String> rulesIds = rules.stream().map(Rule::id).collect(Collectors.toSet());
        List<String> noRulesButRefs = RULES_CACHE.stream().filter(Predicate.not(rulesIds::contains)).toList();
        List<Rule> pseudoRules = new ArrayList<>();
        for(Rule rule : rules){

            if(rule.type()==RuleType.BETWEEN){
                if(noRulesButRefs.contains(rule.refs()[0])){
                    pseudoRules.add(new Rule(rule.refs()[0],RuleType.PSEUDO,"",rule.coordinates(),rule.id(),rule.refs()[1]));
                }
                if(noRulesButRefs.contains(rule.refs()[1])){
                    pseudoRules.add(new Rule(rule.refs()[1],RuleType.PSEUDO,"",rule.coordinates(),rule.id(),rule.refs()[0]));
                }
            } else if(rule.type()==RuleType.FROM){
                if(noRulesButRefs.contains(rule.refs()[0])){
                    pseudoRules.add(new Rule(rule.refs()[0],RuleType.PSEUDO,"",rule.coordinates(),rule.id()));
                }
            }
        }
        return pseudoRules;
    }

    /**
     * The main loop putting everything together that the {@link Rule} supplies
     * @param targetId the ruleId of the target that needs to be found
     * @param rules all the rules we parsed
     * @return the coordinates where the target was found, buried I mean.
     */
    private static Coordinates getCoordinatesForRule(String targetId, List<Rule> rules) {

        Map<String, Coordinates> knownCoordinates = new HashMap<>();
        LinkedList<Rule> queue = new LinkedList<>(rules.stream().filter(r -> r.canEval(knownCoordinates.keySet())).toList());
        while(!queue.isEmpty()){
            while(!queue.isEmpty()) { //maybe not necessary, or may be. who knows. it runs fast now.
                Rule rule = queue.pollFirst();

                knownCoordinates.put(rule.id(), rule.eval(rule.findRefCoordinates(knownCoordinates)));
                if (rule.id().equals(targetId)) {
                    break;
                }
            }
            queue.addAll(rules.stream().filter(r -> r.canEval(knownCoordinates.keySet())).toList());
        }
        return knownCoordinates.get(targetId);
    }


}
