package solutions;

import java.util.*;


public class Day12 extends AbstractDay {

    private static final int DAY_NUMBER = 12;
    private static final String DAY_NAME = "Unfathomable Workshop";
    private static final String ROOM = "Room";
    private static final char ROOM_NAME_T = 'T';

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

        System.out.println("Rooms:");
        roomMap.values().forEach(System.out::println);
    }


    /*
        Build workshop:
        1. recursive deployment of room T
        2. perform a total of eight recursive expansions
        3. then deploy every room on your resulting map in mundane mode
        4. find the shortest path from any empty space in the leftmost column to on any empty space in the rightmost column.
     */
    @Override
    protected String partOne() {
        Day12Room roomT = roomMap.get(ROOM_NAME_T);
        int[][] recursiveAdjacencyRoomT = roomT.getRecursiveAdjacencyArray(); // up, down, left, right
        Map<Integer, int[]> pathsDistancesInCellMap = new HashMap<>();
        char[][] recursiveSchematic = roomT.getRecursiveSchematic();
        int rows = roomT.getRows();
        int cols = roomT.getCols();
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                char name = recursiveSchematic[i][j];
                int vertex = i * cols + j;
                pathsDistancesInCellMap.put(vertex,
                        roomMap.get(name).getShortestPathsBetweenDoorsMundaneSchematic()
                        // top <--> left, top <--> right, top <--> bottom, left <--> right, left <--> bottom, right <--> bottom
                );
            }
        }
        System.out.println("RoomT recursive deployment: pathsDistancesInCellMap = ");
        System.out.println("top <--> left, top <--> right, top <--> bottom, left <--> right, left <--> bottom, right <--> bottom");
        pathsDistancesInCellMap.forEach((key, value) -> {
            System.out.println(key + " -> " + Arrays.toString(value));
        });


        List<Long> pathsAfterDeployment = new ArrayList<>();
        for (int i = 0; i < rows * cols; i++) {
            for (int j = i; j < rows * cols; j++) {
                long shortestPath = findShortestPathFromTo(i, j, pathsDistancesInCellMap, rows);

            }
        }

        return null;
    }

    private long findShortestPathFromTo(int start, int end, Map<Integer, int[]> pathsDistancesInCellMap, int size) {
        Map<Long, Long> pathsMap = new HashMap<>();
        Set<Long> visited = new HashSet<>();
        pathsMap.put((long) start, 0L);
        visited.add((long) start);
        PriorityQueue<long[]> priorityQueue = new PriorityQueue<>(Comparator.comparingLong(dist -> dist[1]));
        priorityQueue.add(new long[]{(long) start, 0L});
        while (!priorityQueue.isEmpty()){
            long[] current = priorityQueue.poll();
            long vertex = current[0];
            long dist = current[1];

        }

        return pathsMap.getOrDefault(end, Long.MAX_VALUE);
    }
    //  379166572840000 --> to low       379_166_572_840_000
    // 2000000000000000 --> to high    2_000_000_000_000_000


    @Override
    protected String partTwo() {


        return null;
    }


}
