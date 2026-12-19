package solutions;


import java.util.*;

public class Day12Room {

    private static final char WALL = '#';
    private static final char EMPTY_SPACE = '.';

    private final char roomName;
    private final int rows;
    private final int cols;
    private final int vertices;
    private final int[][] dirs = new int[][]{{-1, 0}, {1, 0}, {0, -1}, {0, 1}}; // up, down, left, right
    private final int[] doorVertices = new int[4]; // top, left, right, bottom
    private final int[] shortestPathsBetweenDoorsMundaneSchematic = new int[6]; // top-left, top-right, top-down, left-right, left-down, down-right
    private final char[][] recursiveSchematic;
    private final char[][] mundaneSchematic;
    private final int[][] recursiveAdjacencyArray;
    private final List<Integer>[] mundaneAdjacencyLists;


    public Day12Room(char roomName, List<char[]> recursiveSchematic, List<char[]> mundaneSchematic) {
        this.roomName = roomName;
        this.rows = recursiveSchematic.size();
        this.cols = recursiveSchematic.getFirst().length;
        this.vertices = rows * cols;

        this.recursiveSchematic = new char[rows][cols];
        for (int i = 0; i < rows; i++) {
            this.recursiveSchematic[i] = recursiveSchematic.get(i);
        }
        this.mundaneSchematic = new char[rows][cols];
        for (int i = 0; i < rows; i++) {
            this.mundaneSchematic[i] = mundaneSchematic.get(i);
        }
        mundaneAdjacencyLists = new List[vertices];
        fillMundaneAdjacencyLists();
        fillDoorVertices();
        calculateShortestPathsBetweenDoorsMundaneSchematic();
        recursiveAdjacencyArray = new int[vertices][4];
        fillRecursiveAdjacencyLists();
    }


    public char getRoomName() {
        return roomName;
    }

    public int getRows() {
        return rows;
    }

    public int getCols() {
        return cols;
    }

    public char[][] getRecursiveSchematic() {
        return recursiveSchematic;
    }

    public char[][] getMundaneSchematic() {
        return mundaneSchematic;
    }

    public int getVertices() {
        return vertices;
    }

    public int[] getDoorVertices() {
        return doorVertices;
    }  // top, left, right, bottom

    public int[] getShortestPathsBetweenDoorsMundaneSchematic() {
        return shortestPathsBetweenDoorsMundaneSchematic;
    } // top <--> left, top <--> right, top <--> bottom, left <--> right, left <--> bottom, right <--> bottom

    public List<Integer>[] getMundaneAdjacencyLists() {
        return mundaneAdjacencyLists;
    }

    public int[][] getRecursiveAdjacencyArray() {
        return recursiveAdjacencyArray;
    } // up, down, left, right


    // top, left, right, bottom
    private void fillDoorVertices() {
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                if (mundaneSchematic[i][j] == EMPTY_SPACE) {
                    int currentVertex = i * cols + j;
                    if (i == 0) doorVertices[0] = currentVertex;
                    if (j == 0) doorVertices[1] = currentVertex;
                    if (j == cols - 1) doorVertices[2] = currentVertex;
                    if (i == rows - 1) doorVertices[3] = currentVertex;
                }
            }
        }
    }

    private void fillMundaneAdjacencyLists() {
        for (int i = 0; i < vertices; i++) {
            mundaneAdjacencyLists[i] = new ArrayList<>();
        }
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                if (mundaneSchematic[i][j] == EMPTY_SPACE) {
                    int currentVertex = i * cols + j;
                    for (int[] dir : dirs) {
                        int newRow = i + dir[0];
                        int newCol = j + dir[1];
                        if (newRow >= 0 && newRow < rows && newCol >= 0 && newCol < cols) {
                            if (mundaneSchematic[newRow][newCol] == EMPTY_SPACE) {
                                mundaneAdjacencyLists[currentVertex].add(newRow * cols + newCol);
                            }
                        }
                    }
                }
            }
        }
    }

    private void calculateShortestPathsBetweenDoorsMundaneSchematic() {
        // top-left, top-right, top-down, left-right, left-down, down-right
        int index = 0;
        for (int i = 0; i < doorVertices.length - 1; i++) {
            for (int j = i + 1; j < doorVertices.length; j++) {
                shortestPathsBetweenDoorsMundaneSchematic[index] = findShortestPathFromTo(doorVertices[i], doorVertices[j]);
                index++;
            }
        }
    }

    private int findShortestPathFromTo(int start, int end) {
        Set<Integer> visited = new HashSet<>();
        Map<Integer, Integer> distancesMap = new HashMap<>();
        visited.add(start);
        distancesMap.put(start, 0);
        PriorityQueue<int[]> priorityQueue = new PriorityQueue<>(
                Comparator.comparingInt(dist -> dist[1]));
        priorityQueue.add(new int[]{start, 0});
        while (!priorityQueue.isEmpty()) {
            int[] currentDist = priorityQueue.poll();
            int vertex = currentDist[0];
            int dist = currentDist[1];
            int newDist = dist + 1;
            for (int neighbour : mundaneAdjacencyLists[vertex]) {
                distancesMap.merge(neighbour, newDist, Math::min);
                if (visited.add(neighbour)) {
                    priorityQueue.add(new int[]{neighbour, newDist});
                }
            }
        }
        return distancesMap.getOrDefault(end, Integer.MAX_VALUE);
    }

    private void fillRecursiveAdjacencyLists() {
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                int currentVertex = i * cols + j;
                int index = 0;
                for (int[] dir : dirs) {
                    int newRow = i + dir[0];
                    int newCol = j + dir[1];
                    if (newRow >= 0 && newRow < rows && newCol >= 0 && newCol < cols) {
                        recursiveAdjacencyArray[currentVertex][index] = recursiveSchematic[newRow][newCol];
                    } else {
                        recursiveAdjacencyArray[currentVertex][index] = -1;
                    }
                    index++;
                }
            }
        }
    }


    @Override
    public String toString() {
        return "Day12Room{" +
                "roomName='" + roomName + '\'' +
                ", recursiveSchematic=" + Arrays.deepToString(recursiveSchematic) +
                ", mundaneSchematic=" + Arrays.deepToString(mundaneSchematic) +
                ", doorVertices=" + Arrays.toString(doorVertices) +
                ", adjacencyLists=" + Arrays.toString(mundaneAdjacencyLists) +
                ", shortestPathsBetweenDoors=" + Arrays.toString(shortestPathsBetweenDoorsMundaneSchematic) +
                ", recursiveAdjacencyArray=" + Arrays.deepToString(recursiveAdjacencyArray) +
                '}';
    }
}
