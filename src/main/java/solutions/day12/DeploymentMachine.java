package solutions.day12;

import java.util.*;
import java.util.stream.IntStream;

public final class DeploymentMachine {

    private DeploymentMachine() {
        // as utility class
    }

    /* doors are graph vertices, inner doors collapsed as one but +1 to edges
      0   1   2   3   4
    5   6   7   8   9   10
      11  12  13  14  15
    16  17  18  19  20  21
      22  23  24  25  26
    27  28  29  30  31  32
      33  34  35  36  37
    38  39  40  41  42  43
      44  45  46  47  48
    49  50  51  52  53  54
      55  56  57  58  59
   */
    static List<ShortestPathFromDoorToDoor> deployRoomInRecursiveMode(
            int doorsInRoom, char[][] recursiveSchematic, Map<Character, List<ShortestPathFromDoorToDoor>> roomPathsMap) {

        int size = recursiveSchematic.length;
        int graphVertices = calculateGraphVertices(doorsInRoom, size);

        Map<Integer, List<ShortestPathFromDoorToDoor>> pathsBetweenDoorsInInnerRoomsMap =
                getPathsInInnerRoomsMap(recursiveSchematic, roomPathsMap);
        Map<Integer, List<Edge>> edgesMap = buildEdgesMap(size, pathsBetweenDoorsInInnerRoomsMap);

        return calculateShortestPathsBetweenOuterDoors(graphVertices, size, edgesMap);
    }


    private static int calculateGraphVertices(int doorsInRoom, int size) {
        return size * doorsInRoom + (size * size * doorsInRoom - size * doorsInRoom) / 2;
    }

    private static Map<Integer, List<ShortestPathFromDoorToDoor>> getPathsInInnerRoomsMap(
            char[][] recursiveSchematic, Map<Character, List<ShortestPathFromDoorToDoor>> roomPathsMap) {

        Map<Integer, List<ShortestPathFromDoorToDoor>> pathsBetweenDoorsInInnerRoomsMap = new HashMap<>();
        int size = recursiveSchematic.length;
        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                char innerRoomName = recursiveSchematic[row][col];
                int innerRoomIndex = row * size + col;  // 0 -> size*size
                pathsBetweenDoorsInInnerRoomsMap.put(innerRoomIndex, roomPathsMap.get(innerRoomName));
            }
        }
        return pathsBetweenDoorsInInnerRoomsMap;
    }

    private static Map<Integer, List<Edge>> buildEdgesMap(
            int size, Map<Integer, List<ShortestPathFromDoorToDoor>> pathsBetweenDoorsInInnerRoomsMap) {

        Map<Integer, List<Edge>> edgesMap = new HashMap<>();
        for (int innerRoomIndex = 0; innerRoomIndex < pathsBetweenDoorsInInnerRoomsMap.size(); innerRoomIndex++) {
            List<ShortestPathFromDoorToDoor> innerRoomPaths = pathsBetweenDoorsInInnerRoomsMap.get(innerRoomIndex);
            for (ShortestPathFromDoorToDoor currentPath : innerRoomPaths) {
                int vertexFrom = getGraphVertexOfDoorFromInnerRoom(size, innerRoomIndex, currentPath.doorFrom());
                int vertexTo = getGraphVertexOfDoorFromInnerRoom(size, innerRoomIndex, currentPath.doorTo());
                long cost = currentPath.cost() + 1; // inner doors collapsed as one but +1 to edge
                edgesMap.computeIfAbsent(vertexFrom, key -> new ArrayList<>())
                        .add(new Edge(vertexTo, cost));
                edgesMap.computeIfAbsent(vertexTo, key -> new ArrayList<>())
                        .add(new Edge(vertexFrom, cost));
            }
        }
        return edgesMap;
    }

    private static int getGraphVertexOfDoorFromInnerRoom(int size, int innerRoomIndex, Door door) {
        Side doorSide = door.side();
        int topDoorVertex = innerRoomIndex + (innerRoomIndex / size) * (size + 1);
        return switch (doorSide) {
            case TOP -> topDoorVertex;
            case LEFT -> topDoorVertex + size;
            case RIGHT -> topDoorVertex + size + 1;
            case BOTTOM -> topDoorVertex + 2 * size + 1;
        };
    }

    private static List<ShortestPathFromDoorToDoor> calculateShortestPathsBetweenOuterDoors(
            int vertices, int size, Map<Integer, List<Edge>> edgesMap) {

        List<ShortestPathFromDoorToDoor> pathsBetweenOuterDoors = new ArrayList<>();
        List<Integer> externalDoorVertices = IntStream
                .range(0, vertices)
                .filter(i -> i < size  // top
                        || i >= (vertices - size)  // bottom
                        || i % (2 * size + 1) == size  // left
                        || i % (2 * size + 1) == 2 * size)   // right
                .boxed()
                .toList();
        for (int i = 0; i < externalDoorVertices.size(); i++) {
            for (int j = i + 1; j < externalDoorVertices.size(); j++) {
                int vertexFrom = externalDoorVertices.get(i);
                int vertexTo = externalDoorVertices.get(j);
                long path = findShortestPathFromTo(vertexFrom, vertexTo, edgesMap);
                if (path < Long.MAX_VALUE) {
                    path -= 1;
                    Door doorFrom = getDoorFromVertex(vertexFrom, size, vertices);
                    Door doorTo = getDoorFromVertex(vertexTo, size, vertices);
                    pathsBetweenOuterDoors.add(new ShortestPathFromDoorToDoor(doorFrom, doorTo, path));
                }
            }
        }
        return pathsBetweenOuterDoors;
    }

    private static long findShortestPathFromTo(int start, int end, Map<Integer, List<Edge>> edgesMap) {
        Map<Integer, Long> distancesMap = new HashMap<>();
        distancesMap.put(start, 0L);
        PriorityQueue<long[]> priorityQueue = new PriorityQueue<>(Comparator.comparingLong(dist -> dist[1]));
        priorityQueue.add(new long[]{(long) start, 0});
        while (!priorityQueue.isEmpty()) {
            long[] current = priorityQueue.poll();
            int vertex = (int) current[0];
            long dist = current[1];
            if (dist > distancesMap.getOrDefault(vertex, Long.MAX_VALUE)) {
                continue;
            }
            if (!edgesMap.containsKey(vertex)) continue;
            List<Edge> edges = edgesMap.get(vertex);
            for (Edge edge : edges) {
                int neighbour = edge.to();
                long costToNeighbour = edge.cost();
                long distToNeighbour = dist + costToNeighbour;
                if (distToNeighbour < distancesMap.getOrDefault(neighbour, Long.MAX_VALUE)) {
                    distancesMap.put(neighbour, distToNeighbour);
                    priorityQueue.add(new long[]{neighbour, distToNeighbour});
                }
            }
        }
        return distancesMap.getOrDefault(end, Long.MAX_VALUE);
    }

    private static Door getDoorFromVertex(int vertex, int size, int vertices) {
        Door door = null;
        if (vertex < size) { // top doors
            door = new Door(Side.TOP, vertex);
        }
        if (vertex >= vertices - size) { // bottom doors
            door = new Door(Side.BOTTOM, (vertex - (vertices - size)));
        }
        if (vertex % (2 * size + 1) == size) {
            door = new Door(Side.LEFT, vertex / (2 * size + 1));
        }
        if (vertex % (2 * size + 1) == 2 * size) {
            door = new Door(Side.RIGHT, vertex / (2 * size + 1));
        }
        return door;
    }

}
