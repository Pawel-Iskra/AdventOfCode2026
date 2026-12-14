package solutions;

import java.util.*;


public class Day10 extends AbstractDay {

    private static final int DAY_NUMBER = 10;
    private static final String DAY_NAME = "Icy Expanse";

    private enum Dir {
        U, D, L, R   // up, down, left, right
    }

    private record Position(int[] positions) {
        @Override
        public boolean equals(Object other) {
            if (!(other instanceof Position(int[] otherPositions))) return false;
            return Arrays.equals(positions, otherPositions);
        }

        @Override
        public int hashCode() {
            return Arrays.hashCode(positions);
        }
    }

    private record AStarNode(Position position, int pathCost, int heuristic) {
        private int estimatedTotalCost() {
            return pathCost + heuristic;
        }
    }

    private static final Dir[] DIRS = Dir.values();
    private final List<Day10Region> regions = new ArrayList<>();
    private final List<String> inputData;

    public Day10(List<String> inputData) {
        super(DAY_NAME, DAY_NUMBER);
        this.inputData = inputData;
    }


    @Override
    protected void prepareData() {
        List<String> currentInputLines = new ArrayList<>();
        for (String line : inputData) {
            if (line.isBlank()) {
                Day10Region region = new Day10Region(currentInputLines);
                regions.add(region);
                currentInputLines = new ArrayList<>();
                continue;
            }
            currentInputLines.add(line.strip());
        }
        Day10Region region = new Day10Region(currentInputLines);
        regions.add(region);
    }


    @Override
    protected String partOne() {
        long resultOfMultiplication = 1;
        for (Day10Region region : regions) {
            int[] robotsStartVertices = region.getRobotsStartVertices();
            int[][] shortestDistancesToSheltersPerRobot = region.getShortestDistancesToSheltersPerRobot();
            long regionPathsSum = 0;
            for (int i = 0; i < robotsStartVertices.length; i++) {
                long path = shortestDistancesToSheltersPerRobot[i][robotsStartVertices[i]];
                if (path != Integer.MAX_VALUE) regionPathsSum += path;
            }
//            System.out.println("regionPathsSum = " + regionPathsSum);
            resultOfMultiplication *= regionPathsSum;
        }
        return String.valueOf(resultOfMultiplication);
    }


    @Override
    protected String partTwo() {
        long multiplication = 1;
        for (Day10Region region : regions) {
            long start = System.currentTimeMillis();
            int[] sheltersVertices = region.getSheltersVertices();
            int[] robotsStartVertices = region.getRobotsStartVertices();
            int[][] nextVertexTable = region.getNextVertexTable();
            int[][] shortestDistancesToShelters = region.getShortestDistancesToSheltersPerRobot();
            Position startPosition = new Position(robotsStartVertices);
            Position endPosition = new Position(sheltersVertices);
            int robots = region.getRobotsAmount();
            long regionResult;
            if (robots < 5) {
//                System.out.println("layered BFS optimized");
                regionResult = findShortestPathMovingAllRobotsLayeredBfsOptimized(
                        startPosition, endPosition, nextVertexTable);
            } else {
//                System.out.println("A* heuristic algorithm");
                regionResult = findShortestPathMovingAllRobotsHeuristicAlgorithmAStar(
                        startPosition, endPosition, nextVertexTable, shortestDistancesToShelters);
            }
//            System.out.println("regionResult = " + regionResult);
            multiplication *= regionResult;
            long end = System.currentTimeMillis();
//            System.out.println("time = %s,%s s".formatted(((end - start) / 1000), (end - start)));
        }

        return String.valueOf(multiplication);
    }


    // works fine up to 8 robots
    private int findShortestPathMovingAllRobotsLayeredBfsOptimized(Position startPosition, Position endPosition,
                                                                   int[][] nextVertexTable) {
        Set<Position> visited = new HashSet<>();
        ArrayDeque<Position> currentLayer = new ArrayDeque<>();
        ArrayDeque<Position> nextLayer = new ArrayDeque<>();
        int distance = 0;
        visited.add(startPosition);
        currentLayer.add(startPosition);
        while (!currentLayer.isEmpty()) {

            while (!currentLayer.isEmpty()) {
                Position currentPosition = currentLayer.poll();
                if (currentPosition.equals(endPosition)) {
                    return distance;
                }

                for (Dir dir : DIRS) {
                    Position positionAfterMove = moveAllRobotsOneStep(currentPosition, dir, nextVertexTable);
                    if (visited.add(positionAfterMove)) {
                        nextLayer.add(positionAfterMove);
                    }
                }
            }
            ArrayDeque<Position> temp = currentLayer; // current is empty
            currentLayer = nextLayer;
            nextLayer = temp;
            distance++;
        }
        return Integer.MAX_VALUE;
    }

    private int findShortestPathMovingAllRobotsHeuristicAlgorithmAStar(Position startPosition, Position endPosition,
                                                                       int[][] nextVertexTable, int[][] shortestDistancesToShelters) {
        PriorityQueue<AStarNode> priorityQueue = new PriorityQueue<>(
                Comparator.comparingInt(AStarNode::estimatedTotalCost)
        );
        Map<Position, Integer> bestKnownCostsMap = new HashMap<>();
        int initialHeuristic = calculateHeuristic(startPosition, shortestDistancesToShelters);
        AStarNode starNode = new AStarNode(startPosition, 0, initialHeuristic);
        priorityQueue.add(starNode);
        bestKnownCostsMap.put(startPosition, 0);
        while (!priorityQueue.isEmpty()) {
            AStarNode currentNode = priorityQueue.poll();
            Position currentPosition = currentNode.position();
            Integer bestKnownCost = bestKnownCostsMap.get(currentPosition);
            int currentPathCost = currentNode.pathCost();
            if (currentPathCost > bestKnownCost) continue;
            if (endPosition.equals(currentPosition)) {
                return currentNode.pathCost();
            }
            for (Dir dir : DIRS) {
                Position positionAfterMove = moveAllRobotsOneStep(currentPosition, dir, nextVertexTable);
                int pathCostAfterMove = currentPathCost + 1;
                Integer previousBestCost = bestKnownCostsMap.get(positionAfterMove);
                if (previousBestCost != null && previousBestCost <= pathCostAfterMove) continue;
                bestKnownCostsMap.put(positionAfterMove, pathCostAfterMove);
                int heuristic = calculateHeuristic(positionAfterMove, shortestDistancesToShelters);
                AStarNode afterMoveNode = new AStarNode(
                        positionAfterMove,
                        pathCostAfterMove,
                        heuristic
                );
                priorityQueue.add(afterMoveNode);
            }
        }
        return Integer.MAX_VALUE;
    }

    private int calculateHeuristic(Position position, int[][] shortestDistancesToShelters) {
        int maxDistance = 0;
        int[] positions = position.positions();
        for (int robotIndex = 0; robotIndex < positions.length; robotIndex++) {
            int currentDist = shortestDistancesToShelters[robotIndex][positions[robotIndex]];
            maxDistance = Math.max(maxDistance, currentDist);
        }
        return maxDistance;
    }

    private Position moveAllRobotsOneStep(Position startPosition, Dir dir, int[][] nextVertexTable) {
        boolean changed = false;
        int[] startPositions = startPosition.positions();
        int[] endPositions = new int[startPositions.length];
        for (int i = 0; i < startPositions.length; i++) {
            endPositions[i] = nextVertexTable[startPositions[i]][dir.ordinal()];
            changed = (startPositions[i] != endPositions[i] || changed);
        }
        return changed ? new Position(endPositions) : startPosition;
    }

}
