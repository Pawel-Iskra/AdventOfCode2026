package solutions.day12;

import solutions.AbstractDay;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


public class Day12 extends AbstractDay {

    private static final int DAY_NUMBER = 12;
    private static final String DAY_NAME = "Unfathomable Workshop";
    private static final String ROOM = "Room";
    private static final int DOORS_IN_ROOM = 4;
    private static final char ROOM_NAME_T = 'T';
    private static final int RECURSIVE_DEPLOYMENTS = 8;

    private final Map<Character, Room> roomMap = new HashMap<>();
    private final List<String> inputData;

    public Day12(List<String> inputData) {
        super(DAY_NAME, DAY_NUMBER);
        this.inputData = inputData;
    }


    @Override
    protected void prepareData() {
        boolean readRecursiveSchematic = false;
        boolean readMundaneSchematic = false;
        List<char[]> recursiveSchematic = new ArrayList<>();
        List<char[]> mundaneSchematic = new ArrayList<>();
        char roomName = 0;

        for (String line : inputData) {
            if (line.contains(ROOM)) {
                roomName = line.charAt(line.indexOf("\"") + 1);
                readRecursiveSchematic = true;
                continue;
            }
            if (line.isBlank()) {
                if (!recursiveSchematic.isEmpty()) {
                    readRecursiveSchematic = false;
                    readMundaneSchematic = true;
                }
                if (!mundaneSchematic.isEmpty()) {
                    readMundaneSchematic = false;
                    readRecursiveSchematic = true;
                    roomMap.put(roomName, new Room(recursiveSchematic, mundaneSchematic));
                    recursiveSchematic = new ArrayList<>();
                    mundaneSchematic = new ArrayList<>();
                }
                continue;
            }
            if (readRecursiveSchematic) {
                recursiveSchematic.add(line.strip().toCharArray());
            }
            if (readMundaneSchematic) {
                mundaneSchematic.add(line.strip().toCharArray());
            }
        }
        roomMap.put(roomName, new Room(recursiveSchematic, mundaneSchematic));
    }


    /*
        Build workshop:
        0. The diagram consists of a square grid of characters
        1. start with the recursive deployment of room T
        2. perform a total of eight recursive expansions (of resulted room T rec deploy )
        3. then deploy every room on your resulting map in mundane mode
        4. find the shortest path from any leftmost column to on any rightmost column.
     */
    @Override
    protected String partOne() {
        List<Character> roomNames = roomMap.keySet().stream().toList();

        // mundane deployment
        Map<Character, List<ShortestPathFromDoorToDoor>> pathsInRoomMap = new HashMap<>();
        for (char name : roomNames) {
            pathsInRoomMap.put(name, roomMap.get(name).getShortestPathsInRoomAfterMundaneDeployment());
        }

        // recursive deployments: initial + 8x = 9
        for (int level = 0; level <= RECURSIVE_DEPLOYMENTS; level++) {
            Map<Character, List<ShortestPathFromDoorToDoor>> nextPathsInRoomMap = new HashMap<>();
            for (char name : roomNames) {
                List<ShortestPathFromDoorToDoor> pathsInRoomAfterDeployment = DeploymentMachine.deployRoomInRecursiveMode(
                        DOORS_IN_ROOM, roomMap.get(name).getRecursiveSchematic(), pathsInRoomMap
                );
                nextPathsInRoomMap.put(name, pathsInRoomAfterDeployment);
            }
            pathsInRoomMap = nextPathsInRoomMap;
        }

        long minCost = pathsInRoomMap.get(ROOM_NAME_T)
                .stream()
                .filter(path ->
                        path.doorFrom().side().equals(Side.LEFT) && path.doorTo().side().equals(Side.RIGHT))
                .map(ShortestPathFromDoorToDoor::cost)
                .min(Long::compare)
                .orElse(Long.MAX_VALUE);
        return String.valueOf(minCost);
    }


    @Override
    protected String partTwo() {
        // nothing to solve but a button to click :)
        return "Click the button -> [Deliver The Supplies]";
    }

}
