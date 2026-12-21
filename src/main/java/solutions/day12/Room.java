package solutions.day12;

import java.util.*;

public class Room {

    private static final char WALL = '#';
    private static final char EMPTY_SPACE = '.';
    private static final int[][] DIRS_IN_ARRAY = new int[][]{
            {-1, 0}, {1, 0}, {0, -1}, {0, 1}  // up, down, left, right
    };

    private final char roomName;
    private final int roomSize;
    private final int vertices;
    private final char[][] recursiveSchematic;
    private final char[][] mundaneSchematic;
    private final List<Integer>[] mundaneAdjacencyLists;
    private final List<Door> doorsInRoom;
    private final List<ShortestPathFromDoorToDoor> shortestPathsInRoomAfterMundaneDeployment;
    // todo: which final which not


    public Room(char roomName, List<char[]> recursiveSchematic, List<char[]> mundaneSchematic) {
        this.roomName = roomName;
        this.roomSize = recursiveSchematic.size();
        this.vertices = roomSize * roomSize;
        this.recursiveSchematic = new char[roomSize][roomSize];
        for (int i = 0; i < roomSize; i++) {
            this.recursiveSchematic[i] = recursiveSchematic.get(i);
        }
        this.mundaneSchematic = new char[roomSize][roomSize];
        for (int i = 0; i < roomSize; i++) {
            this.mundaneSchematic[i] = mundaneSchematic.get(i);
        }
        mundaneAdjacencyLists = new List[vertices];
        doorsInRoom = new ArrayList<>();
        shortestPathsInRoomAfterMundaneDeployment = new ArrayList<>();

        provideDoorsInRoom();
        fillMundaneSchematicAdjacencyLists();
        calculateShortestPathsBetweenDoorsMundaneSchematic();
    }


    public List<ShortestPathFromDoorToDoor> getShortestPathsInRoomAfterMundaneDeployment() {
        return shortestPathsInRoomAfterMundaneDeployment;
    }

    public char[][] getRecursiveSchematic() {
        return recursiveSchematic;
    }


    private void provideDoorsInRoom() {
        for (int col = 0; col < roomSize; col++) {
            if (mundaneSchematic[0][col] == EMPTY_SPACE) {
                Door door = new Door(Side.TOP, col);
                doorsInRoom.add(door);
            }
        }
        for (int col = 0; col < roomSize; col++) {
            if (mundaneSchematic[roomSize - 1][col] == EMPTY_SPACE) {
                Door door = new Door(Side.BOTTOM, col);
                doorsInRoom.add(door);
            }
        }
        for (int row = 0; row < roomSize; row++) {
            if (mundaneSchematic[row][0] == EMPTY_SPACE) {
                Door door = new Door(Side.LEFT, row);
                doorsInRoom.add(door);
            }
        }
        for (int row = 0; row < roomSize; row++) {
            if (mundaneSchematic[row][roomSize - 1] == EMPTY_SPACE) {
                Door door = new Door(Side.RIGHT, row);
                doorsInRoom.add(door);
            }
        }
    }

    private void fillMundaneSchematicAdjacencyLists() {
        for (int i = 0; i < vertices; i++) {
            mundaneAdjacencyLists[i] = new ArrayList<>();
        }
        for (int row = 0; row < roomSize; row++) {
            for (int col = 0; col < roomSize; col++) {
                if (mundaneSchematic[row][col] == EMPTY_SPACE) {
                    int currentVertex = row * roomSize + col;
                    for (int[] dir : DIRS_IN_ARRAY) {
                        int newRow = row + dir[0];
                        int newCol = col + dir[1];
                        if (newRow >= 0 && newRow < roomSize && newCol >= 0 && newCol < roomSize) {
                            if (mundaneSchematic[newRow][newCol] == EMPTY_SPACE) {
                                mundaneAdjacencyLists[currentVertex].add(newRow * roomSize + newCol);
                            }
                        }
                    }
                }
            }
        }
    }

    private void calculateShortestPathsBetweenDoorsMundaneSchematic() {
        int doors = doorsInRoom.size();
        for (int i = 0; i < doors; i++) {
            Door doorFrom = doorsInRoom.get(i);
            for (int j = i + 1; j < doors; j++) {
                Door doorTo = doorsInRoom.get(j);
                int path = findShortestPathFromTo(getVertexFromDoor(doorFrom), getVertexFromDoor(doorTo));
                if (path < Integer.MAX_VALUE) {
                    shortestPathsInRoomAfterMundaneDeployment.add(new ShortestPathFromDoorToDoor(doorFrom, doorTo, path));
                }
            }
        }
    }

    private int getVertexFromDoor(Door door) {
        int positionInWall = door.position();
        return switch (door.side()) {
            case TOP -> positionInWall;
            case LEFT -> positionInWall * roomSize;
            case RIGHT -> positionInWall * roomSize + roomSize - 1;
            case BOTTOM -> roomSize * (roomSize - 1) + positionInWall;
        };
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
            visited.add(vertex);
            int dist = currentDist[1];
            int newDist = dist + 1;
            for (int neighbour : mundaneAdjacencyLists[vertex]) {
                distancesMap.merge(neighbour, newDist, Math::min);
                if (!visited.contains(neighbour)) {
                    priorityQueue.add(new int[]{neighbour, newDist});
                }
            }
        }
        return distancesMap.getOrDefault(end, Integer.MAX_VALUE);
    }

    @Override
    public String toString() {
        return "Room{" +
                "roomName=" + roomName +
                ", shortestPathsInRoom=" + shortestPathsInRoomAfterMundaneDeployment +
                '}';
    }
}
