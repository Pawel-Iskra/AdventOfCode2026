package solutions;

import java.util.*;
import java.util.stream.Collectors;

public class Day06 extends AbstractDay {

    private static final int DAY_NUMBER = 6;
    private static final String DAY_NAME = "Obscured Airfield";
    private static final int ID_ONE = 1;
    private static final int ID_TWO = 2;
    private static final int ID_THREE = 3;
    private static final String WANTED_ID = "wantedId";

    private final int[][] endPositionIdOneTwoThree = new int[3][2];

    private final Map<Integer, Set<Integer>> adjacencyMap = new HashMap<>();
    private final List<Integer> idsWithTwoConnections = new ArrayList<>();
    private final List<Integer> idsWithFourConnections = new ArrayList<>();
    private final List<String> inputData;

    private int wantedId;

    public Day06(List<String> inputData) {
        super(DAY_NAME, DAY_NUMBER);
        this.inputData = inputData;
    }


    @Override
    protected void prepareData() {
        for (String line : inputData) {
            if (line.contains("->")) {
                if (line.contains(WANTED_ID)) {
                    wantedId = Integer.parseInt(line.replaceAll("\\D", ""));
                } else {
                    String[] lineParts = line.split("->");
                    int id = Integer.parseInt(lineParts[0].strip());
                    String[] coords = lineParts[1].split(",");
                    int endRow = Integer.parseInt(coords[0]);
                    int endCol = Integer.parseInt(coords[1]);
                    endPositionIdOneTwoThree[id - 1][0] = endRow;
                    endPositionIdOneTwoThree[id - 1][1] = endCol;
                }
                continue;
            }
            String[] connectionAsArray = line.strip().split("-");
            int from = Integer.parseInt(connectionAsArray[0]);
            String[] connectedToAsStringArray = connectionAsArray[1].strip().split(",");
            Set<Integer> connectedToAsSet = Arrays.stream(connectedToAsStringArray)
                    .map(Integer::parseInt)
                    .collect(Collectors.toCollection(HashSet::new));
            adjacencyMap.merge(from, connectedToAsSet, (oldSet, newSet) -> {
                oldSet.addAll(newSet);
                return oldSet;
            });
            for (int currentTo : connectedToAsSet) {
                adjacencyMap.merge(currentTo, new HashSet<>(List.of(from)), (oldSet, newSet) -> {
                    oldSet.addAll(newSet);
                    return oldSet;
                });
            }
        }
        idsWithTwoConnections.addAll(adjacencyMap.keySet()
                .stream()
                .filter(key -> adjacencyMap.get(key).size() == 2)
                .toList());
        idsWithFourConnections.addAll(adjacencyMap.keySet()
                .stream()
                .filter(key -> adjacencyMap.get(key).size() == 4)
                .toList());
    }

    @Override
    protected String partOne() {
        // shortest paths from 4connected ids to 2connected Ids (which are corners of square grid)
        List<List<Integer>> shortestPaths = new ArrayList<>();
        for (int currentIdWithFourConn : idsWithFourConnections) {
            List<Integer> currentShortest = new ArrayList<>();
            for (int currentIdWithTwoConn : idsWithTwoConnections) {
                currentShortest.add(shortestPathFromTo(currentIdWithFourConn, currentIdWithTwoConn));
            }
            shortestPaths.add(currentShortest);
        }

        int pathDistanceExpected = (int) Math.sqrt(adjacencyMap.size()) - 1;
        int idInTheMiddle = -1;
        for (int i = 0; i < idsWithFourConnections.size(); i++) {
            List<Integer> currentShortest = shortestPaths.get(i);
            if (currentShortest.stream().allMatch(path -> path == pathDistanceExpected)) {
                idInTheMiddle = idsWithFourConnections.get(i);
                break;
            }
        }
        return String.valueOf(idInTheMiddle);
    }


    private record DistanceToStart(int id, int distanceToStart) {
    }

    private int shortestPathFromTo(int startId, int endId) {
        Map<Integer, Integer> distancesMap = new HashMap<>(adjacencyMap.size());
        adjacencyMap.keySet().forEach(
                key -> distancesMap.put(key, Integer.MAX_VALUE)
        );
        distancesMap.put(startId, 0);

        PriorityQueue<DistanceToStart> queue = new PriorityQueue<>(
                Comparator.comparingInt(DistanceToStart::distanceToStart));
        queue.add(new DistanceToStart(startId, 0));
        while (!queue.isEmpty()) {
            DistanceToStart current = queue.poll();
            int currentId = current.id();
            int currentDistance = current.distanceToStart();
            if (currentDistance > distancesMap.get(currentId)) continue;
            if (currentId == endId) break;

            for (int neighbour : adjacencyMap.get(currentId)) {
                int newDistance = currentDistance + 1;
                if (newDistance < distancesMap.get(neighbour)) {
                    distancesMap.put(neighbour, newDistance);
                    queue.add(new DistanceToStart(neighbour, newDistance));
                }
            }
        }
        return distancesMap.get(endId);
    }


    @Override
    protected String partTwo() {
        /*
        idsWithTwoConnections = [103, 369, 957, 1341]
        Shortest paths:
         103->369 = 40
         103->957 = 40
         103->1341 = 80
         369->957 = 80
         369->1341 = 40
         957->1341 = 40

                40
        103-------------957                         2026 -> 103 = 48
         |          |    |                          2026 -> 369 = 36
         |          |    |   4                      2026 -> 957 = 44
         |--------2026---|   0                      2026 -> 1341 = 32  ==> 2026: row=26,col=22
         |          |    |
        369-------------1341

         1 -> 103 = 17                              2 -> 103 = 64
         1 -> 369 = 49                              2 -> 369 = 38
         1 -> 957 = 31                              2 -> 957 = 42
         1 -> 1341 = 63  ===> 1: row=4,col=13       2 -> 1341 = 16  ==> 2: row=33,col=31

         3 -> 103 = 13
         3 -> 369 = 35
         3 -> 957 = 45
         3 -> 1341 = 67  ==> 3: row=9,col=4
         */

        int squareSide = (int) Math.sqrt(adjacencyMap.size()) - 1;

        int topLeftIndex = 0;
        int[] corners = getCornersFromTopLeft(topLeftIndex, squareSide, idsWithTwoConnections);

        int[] startPositionWantedId = calculateIdPosition(wantedId, squareSide, corners);

        int[] startPositionIdOne = calculateIdPosition(ID_ONE, squareSide, corners);

        int[] startPositionIdTwo = calculateIdPosition(ID_TWO, squareSide, corners);

        int[] startPositionIdThree = calculateIdPosition(ID_THREE, squareSide, corners);

        int[] rowCoefficients = calculateCoefficients(
                new int[][]{startPositionIdOne, startPositionIdTwo, startPositionIdThree},
                new int[]{endPositionIdOneTwoThree[0][0], endPositionIdOneTwoThree[1][0], endPositionIdOneTwoThree[2][0]}
        );
        int endRow2026 = rowCoefficients[0] * startPositionWantedId[0]
                + rowCoefficients[1] * startPositionWantedId[1]
                + rowCoefficients[2];

        int[] columnCoefficients = calculateCoefficients(
                new int[][]{startPositionIdOne, startPositionIdTwo, startPositionIdThree},
                new int[]{endPositionIdOneTwoThree[0][1], endPositionIdOneTwoThree[1][1], endPositionIdOneTwoThree[2][1]}
        );
        int endColumn2026 = columnCoefficients[0] * startPositionWantedId[0]
                + columnCoefficients[1] * startPositionWantedId[1]
                + columnCoefficients[2];

        return endRow2026 + "," + endColumn2026;
    }

    private int[] calculateCoefficients(int[][] starts, int[] ends) {
        int x1 = starts[0][0], y1 = starts[0][1];
        int x2 = starts[1][0], y2 = starts[1][1];
        int x3 = starts[2][0], y3 = starts[2][1];

        // subtract first from second and third
        int p = ends[1] - ends[0];
        int q = ends[2] - ends[0];

        int dx1 = x2 - x1;
        int dy1 = y2 - y1;
        int dx2 = x3 - x1;
        int dy2 = y3 - y1;
        int denominator = dx1 * dy2 - dx2 * dy1;

        int a = (p * dy2 - q * dy1) / denominator;
        int b = (dx1 * q - dx2 * p) / denominator;
        int c = ends[0] - a * x1 - b * y1;

        return new int[]{a, b, c};
    }

    private int[] getCornersFromTopLeft(int topLeftIndex, int squareSide, List<Integer> idsWithTwoConnections) {
        int[] corners = new int[4];
        Arrays.fill(corners, -1);

        int first = idsWithTwoConnections.get(topLeftIndex); // assume it is left top corner
        corners[0] = first;

        for (int i = 0; i < idsWithTwoConnections.size(); i++) {
            if (i == topLeftIndex) continue;
            int currentId = idsWithTwoConnections.get(i);
            int path = shortestPathFromTo(first, currentId);
            if (path == squareSide) {
                if (corners[1] == -1) corners[1] = currentId;
                else corners[3] = currentId;
            } else {
                corners[2] = currentId;
            }
        }
        return corners;
    }

    private int[] calculateIdPosition(int id, int squareSide, int[] corners) {
        int[] pathsFromIdToCorners = new int[4];
        for (int i = 0; i < idsWithTwoConnections.size(); i++) {
            pathsFromIdToCorners[i] = shortestPathFromTo(id, corners[i]);
        }
        return calculatePosition(pathsFromIdToCorners, squareSide);
    }

    private int[] calculatePosition(int[] paths, int squareSide) {
        // assumption: given path lengths are from position to corners
        int rowPosition = (paths[0] - paths[1] + squareSide) / 2;
        int colPosition = rowPosition + paths[1] - squareSide;
        return new int[]{rowPosition, colPosition};
    }


}
