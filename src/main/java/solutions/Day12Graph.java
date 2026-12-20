package solutions;

import java.util.*;


public class Day12Graph {

    enum Side {
        TOP, LEFT, RIGHT, BOTTOM
    }

    public record Door(Side side, int position) {
    }

    public record ShortestPathDoor(Door from, Door to, long cost) {
    }

    public record ShortestPathVertices(int from, int to, long cost) {
    }

    private record Edge(int from, int to, int cost) {
    }


    private final int dirs = 4;
    private final int size;
    private final int doorsInRoom;
    private final int vertices;
    private final int[] cellsDirs;
    private final int[] graphDirs;

    private final List<ShortestPathVertices> graphPathsBetweenDoorVertices;
    private final List<ShortestPathDoor> graphPathsBetweenDoorDoors;
    private final List<Integer>[] doorVertices; // index0-> to, index1->left, index2->right, index3->bottom
    private final List<Integer>[] adjacencyLists;
    private final List<Edge>[] edgesFromVertex;
    private final Map<Integer, int[]> pathsBetweenDoorsInCellMap; // top <--> left, top <--> right, top <--> bottom, left <--> right, left <--> bottom, right <--> bottom
    private final Map<Integer, int[]> doorVerticesInCellMap; // top, left, right, bottom


    public Day12Graph(int size, int doorsInRoom, Map<Integer, int[]> pathsBetweenDoorsInCellMap, Map<Integer, int[]> doorVerticesInCellMap) {
        this.size = size;
        this.doorsInRoom = doorsInRoom;
        this.pathsBetweenDoorsInCellMap = pathsBetweenDoorsInCellMap;
        this.doorVerticesInCellMap = doorVerticesInCellMap;
        cellsDirs = new int[]{-size, size, -1, 1}; // up, down, left, right
        graphDirs = new int[]{-(2 * size + 1), 2 * size + 1, -1, 1}; // up, down, left, right
        vertices = size * doorsInRoom + (size * size * doorsInRoom - size * doorsInRoom) / 2;
        edgesFromVertex = new List[vertices];
        adjacencyLists = new List[vertices];
        for (int i = 0; i < vertices; i++) {
            adjacencyLists[i] = new ArrayList<>();
            edgesFromVertex[i] = new ArrayList<>();
        }
        doorVertices = new List[dirs];
        for (int i = 0; i < dirs; i++) {
            doorVertices[i] = new ArrayList<>();
        }
        graphPathsBetweenDoorVertices = new ArrayList<>();
        graphPathsBetweenDoorDoors = new ArrayList<>();

        buildGraphData();
        calculateShortestPathsBetweenDoors();
    }

    public List<ShortestPathVertices> getGraphPathsBetweenDoorVertices() {
        return graphPathsBetweenDoorVertices;
    }

    public List<ShortestPathDoor> getGraphPathsBetweenDoorDoors() {
        return graphPathsBetweenDoorDoors;
    }


    /* 60 vertices, inner doors collapsed As One but +1 to path
        .   .   .   .   .
      .   .   .   .   .   .
        .   .   .   .   .
      .   .   .   .   .   .
        .   .   .   .   .

        0   1   2   3   4
      5   6   7   8   9   10
        11  12  13  14  15
      16  17  18  19  20  21
        22  23  24  25  26
      27  28  29  30  31  32
        33  34  35  36  37

        ##.## ##.## ##.##
        ##..# ##..# ##..#
        ..#.. ..#.. ..#..
        #...# #...# #...#
        ##.## ##.## ##.##
     */
    private void buildGraphData() { // todo: improve
        int cells = size * size;
        for (int cellIndex = 0; cellIndex < cells; cellIndex++) {
            int[] pathsBetweenDoors = pathsBetweenDoorsInCellMap.get(cellIndex); // t-l, t-r, t-b, l-r, l-b, r-b
            int topLeft = pathsBetweenDoors[0];
            int topRight = pathsBetweenDoors[1];
            int topBottom = pathsBetweenDoors[2];
            int leftRight = pathsBetweenDoors[3];
            int leftBottom = pathsBetweenDoors[4];
            int rightBottom = pathsBetweenDoors[5];

            int topCellVertexGraphIndex = cellIndex + (cellIndex / size) * (size + 1);
            int leftCellVertexGraphIndex = topCellVertexGraphIndex + size;
            int rightCellVertexGraphIndex = topCellVertexGraphIndex + size + 1;
            int bottomCellVertexGraphIndex = topCellVertexGraphIndex + 2 * size + 1;
//
//            System.out.println("topCellVertexGraphIndex = " + topCellVertexGraphIndex);
//            System.out.println("leftCellVertexGraphIndex = " + leftCellVertexGraphIndex);
//            System.out.println("rightCellVertexGraphIndex = " + rightCellVertexGraphIndex);
//            System.out.println("bottomCellVertexGraphIndex = " + bottomCellVertexGraphIndex);


            if (topCellVertexGraphIndex < size) { // top doors
                doorVertices[0].add(topCellVertexGraphIndex);
            }
            if (bottomCellVertexGraphIndex >= vertices - size) { // bottom doors
                doorVertices[3].add(bottomCellVertexGraphIndex);
            }
            if (cellIndex % size == 0) {
                doorVertices[1].add(leftCellVertexGraphIndex);
            }
            if (cellIndex % size == (size - 1)) {
                doorVertices[2].add(rightCellVertexGraphIndex);
            }


            if (topLeft != Integer.MAX_VALUE) {
                Edge topLeftEdge = new Edge(topCellVertexGraphIndex, leftCellVertexGraphIndex, topLeft + 1);
                Edge leftTopEdge = new Edge(leftCellVertexGraphIndex, topCellVertexGraphIndex, topLeft + 1);
                edgesFromVertex[topCellVertexGraphIndex].add(topLeftEdge);
                edgesFromVertex[leftCellVertexGraphIndex].add(leftTopEdge);
                adjacencyLists[topCellVertexGraphIndex].add(leftCellVertexGraphIndex);
                adjacencyLists[leftCellVertexGraphIndex].add(topCellVertexGraphIndex);
            }
            if (topRight != Integer.MAX_VALUE) {
                Edge topRightEdge = new Edge(topCellVertexGraphIndex, rightCellVertexGraphIndex, topRight + 1);
                Edge rightTopEdge = new Edge(rightCellVertexGraphIndex, topCellVertexGraphIndex, topRight + 1);
                edgesFromVertex[topCellVertexGraphIndex].add(topRightEdge);
                edgesFromVertex[rightCellVertexGraphIndex].add(rightTopEdge);
                adjacencyLists[topCellVertexGraphIndex].add(rightCellVertexGraphIndex);
                adjacencyLists[rightCellVertexGraphIndex].add(topCellVertexGraphIndex);
            }
            if (topBottom != Integer.MAX_VALUE) {
                Edge topBottomEdge = new Edge(topCellVertexGraphIndex, bottomCellVertexGraphIndex, topBottom + 1);
                Edge bottomTopEdge = new Edge(bottomCellVertexGraphIndex, topCellVertexGraphIndex, topBottom + 1);
                edgesFromVertex[topCellVertexGraphIndex].add(topBottomEdge);
                edgesFromVertex[bottomCellVertexGraphIndex].add(bottomTopEdge);
                adjacencyLists[topCellVertexGraphIndex].add(bottomCellVertexGraphIndex);
                adjacencyLists[bottomCellVertexGraphIndex].add(topCellVertexGraphIndex);
            }
            if (leftRight != Integer.MAX_VALUE) {
                Edge leftRightEdge = new Edge(leftCellVertexGraphIndex, rightCellVertexGraphIndex, leftRight + 1);
                Edge rightLeftEdge = new Edge(rightCellVertexGraphIndex, leftCellVertexGraphIndex, leftRight + 1);
                edgesFromVertex[leftCellVertexGraphIndex].add(leftRightEdge);
                edgesFromVertex[rightCellVertexGraphIndex].add(rightLeftEdge);
                adjacencyLists[leftCellVertexGraphIndex].add(rightCellVertexGraphIndex);
                adjacencyLists[rightCellVertexGraphIndex].add(leftCellVertexGraphIndex);
            }
            if (leftBottom != Integer.MAX_VALUE) {
                Edge leftBottomEdge = new Edge(leftCellVertexGraphIndex, bottomCellVertexGraphIndex, leftBottom + 1);
                Edge bottomLeftEdge = new Edge(bottomCellVertexGraphIndex, leftCellVertexGraphIndex, leftBottom + 1);
                edgesFromVertex[leftCellVertexGraphIndex].add(leftBottomEdge);
                edgesFromVertex[bottomCellVertexGraphIndex].add(bottomLeftEdge);
                adjacencyLists[leftCellVertexGraphIndex].add(bottomCellVertexGraphIndex);
                adjacencyLists[bottomCellVertexGraphIndex].add(leftCellVertexGraphIndex);
            }
            if (rightBottom != Integer.MAX_VALUE) {
                Edge rightBottomEdge = new Edge(rightCellVertexGraphIndex, bottomCellVertexGraphIndex, rightBottom + 1);
                Edge bottomRightEdge = new Edge(bottomCellVertexGraphIndex, rightCellVertexGraphIndex, rightBottom + 1);
                edgesFromVertex[rightCellVertexGraphIndex].add(rightBottomEdge);
                edgesFromVertex[bottomCellVertexGraphIndex].add(bottomRightEdge);
                adjacencyLists[rightCellVertexGraphIndex].add(bottomCellVertexGraphIndex);
                adjacencyLists[bottomCellVertexGraphIndex].add(rightCellVertexGraphIndex);
            }

        }
//
//        System.out.println("adjacencyLists = " + Arrays.toString(adjacencyLists));
//        System.out.println("edgesFromVertex = " + Arrays.toString(edgesFromVertex));
//        System.out.println("doorVertices = " + Arrays.toString(doorVertices));
    }

    private void calculateShortestPathsBetweenDoors() {
        int[] allDoorVertices = Arrays.stream(doorVertices)
                .flatMap(Collection::stream)
                .mapToInt(Integer::intValue)
                .toArray();
        for (int i = 0; i < allDoorVertices.length; i++) {
            for (int j = i + 1; j < allDoorVertices.length; j++) {
                int from = allDoorVertices[i];
                int to = allDoorVertices[j];
                long path = findShortestPathFromTo(from, to);
                ShortestPathVertices shortestPathVertices = new ShortestPathVertices(from, to, path);
                if (path < Long.MAX_VALUE) {
                    graphPathsBetweenDoorVertices.add(shortestPathVertices);
                    Door doorFrom = getDoor(from);
                    Door doorTo = getDoor(to);
                    ShortestPathDoor shortestPathDoor = new ShortestPathDoor(doorFrom, doorTo, path);
                    graphPathsBetweenDoorDoors.add(shortestPathDoor);
                }
            }
        }

    }

    private Door getDoor(int vertex) {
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

    private long findShortestPathFromTo(int start, int end) {
        Map<Integer, Long> distancesMap = new HashMap<>();
        Set<Integer> visited = new HashSet<>();
        distancesMap.put(start, 0L);
        visited.add(start);

        PriorityQueue<long[]> priorityQueue = new PriorityQueue<>(Comparator.comparingLong(dist -> dist[1]));
        priorityQueue.add(new long[]{(long) start, 0});
        while (!priorityQueue.isEmpty()) {
            long[] current = priorityQueue.poll();
            int vertex = (int) current[0];
            long dist = current[1];
            List<Integer> neighbours = adjacencyLists[vertex];
            List<Edge> edges = edgesFromVertex[vertex];
            for (int neighbour : neighbours) {
                int costToNeighbour = edges
                        .stream()
                        .filter(edge -> edge.to() == neighbour)
                        .map(Edge::cost)
                        .toList()
                        .getFirst();
                long distToNeighbour = dist + costToNeighbour;
                distancesMap.merge(neighbour, distToNeighbour, Math::min);

                if (visited.add(neighbour)) {
                    priorityQueue.add(new long[]{neighbour, distToNeighbour});
                }
            }
        }
        return distancesMap.getOrDefault(end, Long.MAX_VALUE);
    }

}
