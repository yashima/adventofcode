package de.delusions.aoc.advent2026;

import de.delusions.util.Coordinates;
import de.delusions.util.Day;
import de.delusions.util.Direction;
import de.delusions.util.Matrix;
import lombok.Setter;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;

public class Day03 extends Day<Integer> {

    final char TREE = '#';

    public Day03() {
        super("Foggy Forest", 1,273,0,6013);
    }


    @Setter
    List<Coordinates> trees;

    @Setter
    Matrix foggyForest;

    @Override
    public Integer part0(Stream<String> input) {
        foggyForest = Matrix.createFromStream(input);
        foggyForest.setObstacle(TREE);
        trees = foggyForest.findValues(TREE, false);
        return trees.stream().mapToInt(this::findPetrichor).sum();
    }

    @Override
    public Integer part1(Stream<String> input) {
        return trees.stream().mapToInt(this::findPetrichor).sum() + trees.stream().mapToInt(this::findMorePetrichor).sum();
    }

    //Look for all possible square radiusses for which this tree is the upper left corner.
    //each square has a unique upper left corner -> avoid doubles and caching
    Integer findPetrichor(Coordinates tree) {
        int squaresPerTree = 0;
        int radius = 1;
        while(radius<foggyForest.getXLength()){
            squaresPerTree += isSquare(tree, radius) ? 1 : 0;
            radius++;
        }
        return squaresPerTree;
    }

    //Take every set of two trees and check if there are other trees that make it a square.
    //how to avoid doubles? -> only consider try sets where the second tree is east or southeast of the original corner
    //and because we already know the number of non-rotated squares make it southeast. no need to count more than we need
    Integer findMorePetrichor(Coordinates treeOne) {
        AtomicInteger squaresPerTree = new AtomicInteger(0);
        int radius = 1;
            trees.forEach( treeTwo -> {
                if(isRotatedSquare(treeOne,treeTwo)){
                    squaresPerTree.incrementAndGet();
                }
            });
        return squaresPerTree.get();
    }

    /**
     * Checks if the given tree is the upperLeft corner of a valid square of the given radius
     * @param radius the distance to check squares at
     * @return true if this tree is the upperLeft corner of a square of trees
     */
    boolean isSquare(Coordinates tree,int radius){
        return checkCorners(Stream.of(Direction.east, Direction.south, Direction.southeast)
                                       .map(d -> tree.moveTo(d, radius, 0))
                                       .toArray(Coordinates[]::new));
    }

    /**
     * Finds the other two corners of a potential square and checks if they are valid
     * @return true if this corner pair has two opposing corners for a rotated square
     */
    boolean isRotatedSquare(Coordinates treeOne,Coordinates treeTwo){
        //check if tree two is south and east of tree One -> then use the same steps for the other corners
        int southSteps = treeTwo.getX() - treeOne.getX();
        int eastSteps = treeTwo.getY()- treeOne.getY();
        if(eastSteps<=0 || southSteps<=0){
            return false;
        }
        Coordinates treeThree = treeTwo.moveTo(Direction.south, eastSteps, 0).moveTo(Direction.west, southSteps,0);
        Coordinates treeFour = treeThree.moveTo(Direction.west, eastSteps, 0).moveTo(Direction.north,southSteps,0);
        return checkCorners(treeThree, treeFour);
    }

    /**
     * Checks if all calculated corners are a) in the matrix and b) are trees
     * @return true only if all corners are in the matrix and are trees
     */
    boolean checkCorners(Coordinates... corners) {
        return foggyForest.isInTheMatrix(corners) && Arrays.stream(corners).allMatch( c -> foggyForest.isObstacle(c));
    }



}
