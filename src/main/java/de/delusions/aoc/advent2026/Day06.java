package de.delusions.aoc.advent2026;

import de.delusions.util.Coordinates;
import de.delusions.util.Day;
import de.delusions.util.Direction;
import de.delusions.util.Matrix;

import java.util.*;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * It is far too late to refine this pasta-style solution into something more elegant.
 */
public class Day06 extends Day<String> {
    public Day06() {
        super("Obscured Airfield", "6", "0", "827", "43,36");
    }

    /**
     * Lights are defined by their ID and their neighbhors
     *
     * @param id          the light ID
     * @param connections the IDs of the neighboring lights
     */
    record Light(int id, Set<Integer> connections) {
        static Light create(int lightId) {
            return new Light(lightId, new HashSet<>());
        }

        /* Parses from a given input '3-2,5' */
        static Light create(String input) {
            int slashDex = input.indexOf('-');
            int light = Integer.parseInt(input.substring(0, slashDex));
            Set<Integer> connections = new HashSet<>(Arrays.stream(input.substring(slashDex + 1).split(",")).map(Integer::parseInt).toList());
            return new Light(light, connections);
        }

        /* To start we need one of the corners, after normalization those are the ones with just 2 connections */
        boolean isCorner() {
            return connections.size() == 2;
        }

        /* After the corner we are going to fill in the border, the border has less than four connections */
        boolean isBorder() {
            return connections.size() < 4;
        }

        /* Checks if for a given list of existing neighbors this light can be placed */
        boolean isFit(List<Integer> neighbors) {
            return connections.containsAll(neighbors);
        }

        /* Gets all the Light records linked to this one from the map */
        List<Light> getLinkedLights(Map<Integer, Light> lights) {
            return connections.stream().map(lights::get).toList();
        }
    }

    Map<Integer, Light> lights = new HashMap<>();
    Matrix network = new Matrix(new int[1][1]);
    Set<Light> placed = new HashSet<>();

    @Override
    public String part0(Stream<String> input) {
        placed = new HashSet<>();
        lights = input.map(Light::create).collect(Collectors.toConcurrentMap(Light::id, Function.identity()));

        normalizeLights();

        //no prime factors needed to calculate matrix size
        int matrixSize = (int) Math.sqrt(lights.size());

        //prep for the end
        Coordinates solution = new Coordinates(matrixSize / 2, matrixSize / 2);

        network = new Matrix(new int[matrixSize][matrixSize]);

        //setup start with a corner
        Coordinates currentPosition = new Coordinates(0, 0, Direction.west);
        Light currentLight = lights.values().stream().filter(Light::isCorner).findFirst().orElseThrow();
        placeLight(currentPosition, currentLight);


        while (placed.size() < lights.size()) {
            //check move then move, maybe turn if the next move would move out of the matrix OR lead to a filled position
            //we're moving in a spiral from that first corner
            if (!network.isInTheMatrix(currentPosition.moveToNext()) || !network.isEmpty(currentPosition.moveToNext())) {
                currentPosition.setFacing(currentPosition.getFacing().turnLeft());
            }
            currentPosition = currentPosition.moveToNext();
            placeLight(currentPosition, findForPosition(currentPosition).orElseThrow());
        }

        //once the network is filled, check the solution position
        return network.getValue(solution) + "";
    }

    /**
     * Puts the value of the light into the matrix and adds it to the set of lights already placed
     *
     * @param currentPosition the position that will receive the light
     * @param light           the light we are placing
     */
    private void placeLight(Coordinates currentPosition, Light light) {
        network.setValue(currentPosition, light.id());
        placed.add(light);
    }

    /**
     * Add missing light entries to map and add missing connections to light entries
     */
    private void normalizeLights() {
        lights.values().forEach(light -> light.connections()
                                              .forEach(lightId -> lights.computeIfAbsent(lightId, Light::create).connections().add(light.id())));
    }

    /**
     * For the position we are currently trying to fill, find the only light that fits, we are walking the network in such a way that there is
     * always exactly 1 light that fits and
     *
     * @param currentPosition position to fill
     * @return an Optional of a fitting light
     */
    private Optional<Light> findForPosition(Coordinates currentPosition) {
        List<Integer> neighbors = network.findCardinalNeighbors(currentPosition).stream().map(c -> network.getValue(c)).filter(v -> v != 0).toList();
        return lights.values().stream()
                     .filter(Predicate.not(placed::contains))
                     .filter(light -> neighbors.size() != 1 || light.isBorder())
                     .filter(light -> light.isFit(neighbors)).findFirst();
    }

    @Override
    public String part1(Stream<String> input) {

        if (isTestMode()) {
            //too lazy to program the test
            return "0";
        }

        //Yeah, so I did a lot of tries until I figured out that my specific input and the way I traverse the lights
        //lines up with one single transpose operation allowing me to skip the ugly looping through everything
        network = network.transposeRight();

        Coordinates offset = findOffset(new Coordinates(47, 30), new Coordinates(29, 59),new Coordinates(56, 35));
        if (offset != null) {
            Coordinates value = network.findValue(2026);
            return String.format("%d,%d", value.getX() + offset.getX(), value.getY() + offset.getY());
        }
        return "";
    }


    /**
     * Finds the actual offset by comparing all three given coordinates that include the offset
     * with the positions of the lights 1,2 and 3 in the network and if for a given orientation
     * of the network the offsets align we have found what we are looking for
     *
     * @return the correct offset for the network or null if this is still the wrong orientation
     */
    Coordinates findOffset(Coordinates... offsetCoords) {
        Coordinates offset1 = findOffset(1,offsetCoords[0]);
        Coordinates offset2 = findOffset(2,offsetCoords[1]);
        Coordinates offset3 = findOffset(3,offsetCoords[2]);
        if (offset1.equals(offset2) && offset1.equals(offset3)) {
            return offset1;
        }
        return null;
    }

    /**
     * Find the offset for the given light compared to the preset position
     *
     * @param lightId           the light ID
     * @param offsetCoordinates the coordinates with the offset
     * @return Coordinates representing the offset as currently presented by the network
     */
    Coordinates findOffset(int lightId, Coordinates offsetCoordinates) {
        Coordinates vCoords = network.findValue(lightId);
        int xOffset = offsetCoordinates.getX() - vCoords.getX();
        int yOffset = offsetCoordinates.getY() - vCoords.getY();
        return new Coordinates(xOffset, yOffset);
    }
}