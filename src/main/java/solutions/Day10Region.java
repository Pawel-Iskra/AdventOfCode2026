package solutions;

import java.util.*;
import java.util.stream.IntStream;

public class Day10Region {

    private enum Dir {
        U, D, L, R   // up, down, left, right
    }

    private static final int PATH = '.';
    private static final int CRYSTAL = '#';
    private static final int ROBOT = '@';
    private static final int SHELTER = 'S';
    private static final Dir[] DIRS = Dir.values();

    private final int rows;
    private final int cols;
    private final int vertices;
    private final int robots;
    private final int[] regionAsIntArray;
    private final int[] robotsStartVertices;
    private final int[] sheltersVertices;
    private final int[] accessibleVerticesPerRobot;
    private final int[][] nextVertexTable;
    private final int[][] shortestDistancesToSheltersPerRobot;
    private final List<Integer>[] adjacencyLists;

//    private final int bitsPerPosition;
//    private final int lowSlots;
//    private final long positionMask;


    public Day10Region(List<String> inputData) {
        if (inputData == null || inputData.isEmpty()) {
            throw new IllegalArgumentException("InputData empty");
        }
        rows = inputData.size();
        cols = inputData.getFirst().length();
        vertices = rows * cols;
        regionAsIntArray = getInputDataAsIntArray(inputData);
        robotsStartVertices = getSymbolPositionsAsVertices(ROBOT);
        robots = robotsStartVertices.length;
        sheltersVertices = getSymbolPositionsAsVertices(SHELTER);
        adjacencyLists = new List[vertices];
        for (int i = 0; i < vertices; i++) {
            adjacencyLists[i] = getAdjacencyList(i);
        }
        nextVertexTable = new int[vertices][DIRS.length];
        calculateNextVertexTable();
        shortestDistancesToSheltersPerRobot = new int[robots][vertices];
        calculateShortestDistancesToSheltersPerRobot();
        accessibleVerticesPerRobot = new int[robots];
        for (int i = 0; i < robots; i++) {
            accessibleVerticesPerRobot[i] = calculateAccessibleVerticesForRobot(robotsStartVertices[i]);
        }

//        bitsPerPosition = 32 - Integer.numberOfLeadingZeros(vertices - 1);
//        lowSlots = 64 / bitsPerPosition;
//        positionMask = (1L << bitsPerPosition) - 1;
    }

    public int getRobotsAmount() {
        return robots;
    }

    public int[] getRobotsStartVertices() {
        return robotsStartVertices;
    }

    public int[] getSheltersVertices() {
        return sheltersVertices;
    }

    public int[] getAccessibleVerticesPerRobot() {
        return accessibleVerticesPerRobot;
    }

    public int[][] getNextVertexTable() { // [current][dir.ordinal]
        return nextVertexTable;
    }

    public int[][] getShortestDistancesToSheltersPerRobot() {
        return shortestDistancesToSheltersPerRobot;
    }


    private int[] getInputDataAsIntArray(List<String> inputData) {
        return inputData.stream()
                .flatMapToInt(String::chars)
                .toArray();
    }

    private int[] getSymbolPositionsAsVertices(int symbol) {
        return IntStream.range(0, vertices)
                .filter(index -> regionAsIntArray[index] == symbol)
                .toArray();
    }

    private void calculateNextVertexTable() {
        for (int i = 0; i < vertices; i++) {
            boolean isWall = (regionAsIntArray[i] == CRYSTAL);
            for (Dir dir : DIRS) {
                int dirIndex = dir.ordinal();
                int nextVertex = moveOneStep(i, dir);
                boolean isNextWall = regionAsIntArray[nextVertex] == CRYSTAL;
                nextVertexTable[i][dirIndex] = (isWall || isNextWall) ? i : nextVertex;
            }
        }
    }

    private void calculateShortestDistancesToSheltersPerRobot() {
        for (int i = 0; i < robots; i++) {
            int robotsShelterVertex = sheltersVertices[i];
            for (int j = 0; j < vertices; j++) {
                if (regionAsIntArray[j] != CRYSTAL) {
                    shortestDistancesToSheltersPerRobot[i][j] = findShortestPathFromTo(j, robotsShelterVertex);
                }
            }
        }
    }

    private int moveOneStep(int startVertex, Dir dir) {
        int row = startVertex / cols;
        int col = startVertex % cols;
        return switch (dir) {
            case U -> row > 0 ? startVertex - cols : startVertex;
            case D -> row < (rows - 1) ? startVertex + cols : startVertex;
            case L -> col > 0 ? startVertex - 1 : startVertex;
            case R -> col < (cols - 1) ? startVertex + 1 : startVertex;
        };
    }

    private List<Integer> getAdjacencyList(int vertex) {
        List<Integer> neighbours = new ArrayList<>();
        if (regionAsIntArray[vertex] == CRYSTAL) return neighbours;
        for (Dir dir : DIRS) {
            int neighbourVertex = moveOneStep(vertex, dir);
            if (regionAsIntArray[neighbourVertex] == CRYSTAL) continue;
            neighbours.add(neighbourVertex);
        }
        return neighbours;
    }

    private int findShortestPathFromTo(int start, int end) {
        Map<Integer, Integer> shortestDistancesMap = new HashMap<>();
        shortestDistancesMap.put(start, 0);
        Set<Integer> visited = new HashSet<>();
        visited.add(start);

        PriorityQueue<int[]> priorityQueue = new PriorityQueue<>(
                Comparator.comparingInt(distToStart -> distToStart[1])
        );
        priorityQueue.add(new int[]{start, 0}); // {vertex, distToStart}
        while (!priorityQueue.isEmpty()) {
            int[] currentDistToStart = priorityQueue.poll();
            int currentVertex = currentDistToStart[0];
            int currentDist = currentDistToStart[1];

            List<Integer> neighbours = adjacencyLists[currentVertex];
            int newDistance = currentDist + 1;
            for (int neighbour : neighbours) {
//                    shortestDistancesMap.computeIfPresent(neighbour, (key, oldDist) -> Math.min(oldDist, newDistance));
//                    shortestDistancesMap.putIfAbsent(neighbour, newDistance);
                shortestDistancesMap.merge(neighbour, newDistance, Math::min);
                if (visited.add(neighbour)) {
                    priorityQueue.add(new int[]{neighbour, newDistance});
                }
            }
        }
        return shortestDistancesMap.getOrDefault(end, Integer.MAX_VALUE);
    }

    private int calculateAccessibleVerticesForRobot(int robotsStartVertex) {
        Set<Integer> visited = new HashSet<>();
        visited.add(robotsStartVertex);
        ArrayDeque<Integer> queue = new ArrayDeque<>();
        queue.add(robotsStartVertex);
        while (!queue.isEmpty()) {
            int current = queue.poll();
            visited.add(current);
            List<Integer> neighbours = adjacencyLists[current];
            for (int neighbour : neighbours) {
                if (visited.add(neighbour)) {
                    queue.add(neighbour);
                }
            }
        }
        return visited.size();
    }


    // Notes - possible optimizations:
    // 1. Positions -> once calculated hash
    // 2. PositionsAsTwoLongs

    // lowSlots = 64 / bitsPerPosition => e.g. if vertices=500 (means index to 499) => 9 bits
    private record PositionAsLongs(long low, long high) {
    }

    // encode from int[] to two longs
//    private PositionAsLongs encodePosition(int[] positions) {
//        long low = 0;
//        long high = 0;
//
//        if (positions.length * bitsPerPosition > 128) {
//            throw new IllegalArgumentException("Too many robots for position as two longs");
//        }
//
//        for (int i = 0; i < positions.length; i++) {
//            if (i < lowSlots) {
//                low |= (long) positions[i] << (i * bitsPerPosition);
//            } else {
//                high |= (long) positions[i] << ((i - lowSlots) * bitsPerPosition);
//            }
//        }
//
//        return new PositionAsLongs(low, high);
//    }
//
//    private int decodeRobotPosition(PositionAsLongs position, int robotIndex) {
//        if (robotIndex < lowSlots) {
//            return (int) ((position.low() >>> (robotIndex * bitsPerPosition)) & positionMask);
//        }
//        return (int) ((position.high() >>> ((robotIndex - lowSlots) * bitsPerPosition)) & positionMask);
//    }


    private class Position {
        private final int[] positions;
        private final int hash;

        private Position(int[] positions) {
            this.positions = positions;
            this.hash = Arrays.hashCode(positions);
        }

        public int[] getPositions() {
            return positions;
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (!(obj instanceof Position otherPosition)) return false;
            return Arrays.equals(positions, otherPosition.positions);
        }

        @Override
        public int hashCode() {
            return hash;
        }
    }

}
