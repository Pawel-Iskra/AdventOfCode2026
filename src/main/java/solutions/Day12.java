package solutions;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


public class Day12 extends AbstractDay {

    private static final int DAY_NUMBER = 12;
    private static final String DAY_NAME = "Unfathomable Workshop";
    private static final String ROOM = "Room";
    private static final char ROOM_NAME_T = 'T';
    private static final int DOORS_IN_ROOM = 4;

    private final Map<Character, Day12Room> roomMap = new HashMap<>();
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

            if (line.isBlank() && readMundaneSchematic) {
                readMundaneSchematic = false;
                Day12Room newRoom = new Day12Room(roomName, recursiveSchematic, mundaneSchematic);
                roomMap.put(roomName, newRoom);
                recursiveSchematic = new ArrayList<>();
                mundaneSchematic = new ArrayList<>();
            }

            if (readRecursiveSchematic && line.isBlank() && !recursiveSchematic.isEmpty()) {
                readRecursiveSchematic = false;
                readMundaneSchematic = true;
            }

            if (readRecursiveSchematic) {
                if (line.isBlank()) continue;
                recursiveSchematic.add(line.strip().toCharArray());
            }

            if (readMundaneSchematic) {
                if (line.isBlank()) continue;
                mundaneSchematic.add(line.strip().toCharArray());
            }
        }
        Day12Room newRoom = new Day12Room(roomName, recursiveSchematic, mundaneSchematic);
        roomMap.put(roomName, newRoom);

//        System.out.println("Rooms:");
//        roomMap.values().forEach(System.out::println);
    }


    /*
        Build workshop:
        0. The diagram consists of a square grid of characters
        1. recursive deployment of room T
        2. perform a total of eight recursive expansions
        3. then deploy every room on your resulting map in mundane mode
        4. find the shortest path from any empty space in the leftmost column to on any empty space in the rightmost column.
     */
    @Override
    protected String partOne() {
        Map<Character, List<Day12Graph.ShortestPath>> roomShortestPathsBetweenDoorsMap = new HashMap<>();
        roomMap.forEach((name, currentRoom) -> {
            Map<Integer, int[]> pathsBetweenDoorsInCellMap = new HashMap<>();
            Map<Integer, int[]> doorVerticesInCellMap = new HashMap<>();
            char[][] recursiveSchematic = currentRoom.getRecursiveSchematic();
            int rows = currentRoom.getRows();
            int cols = currentRoom.getCols();
            for (int i = 0; i < rows; i++) {
                for (int j = 0; j < cols; j++) {
                    char innerRoomName = recursiveSchematic[i][j];
                    int vertex = i * cols + j;
                    pathsBetweenDoorsInCellMap.put(vertex, roomMap.get(innerRoomName).getShortestPathsBetweenDoorsMundaneSchematic());
                    doorVerticesInCellMap.put(vertex, roomMap.get(innerRoomName).getDoorVertices());
                }
            }
            Day12Graph currentGraph = new Day12Graph(rows, DOORS_IN_ROOM, pathsBetweenDoorsInCellMap, doorVerticesInCellMap);
            List<Day12Graph.ShortestPath> shortestPaths = currentGraph.getGraphPathsBetweenDoors();
            roomShortestPathsBetweenDoorsMap.put(name, shortestPaths);
        });

        System.out.println("roomShortestPathsBetweenDoorsMap = ");
        roomShortestPathsBetweenDoorsMap.forEach((key, value) -> {
            System.out.println(key + " -> " + value);
        });


        return null;
    }


    //  379166572840000 --> to low       379_166_572_840_000
    // 2000000000000000 --> to high    2_000_000_000_000_000


    @Override
    protected String partTwo() {


        return null;
    }


}
