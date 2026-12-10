package solutions;

import java.util.*;


public class Day07 extends AbstractDay {

    private static final int DAY_NUMBER = 7;
    private static final String DAY_NAME = "Lava Flows";
    private static final String SHOVEL = "SHOVEL";
    private static final String GIANT_X = "X";
    private static final String IS_AT = " is at";
    private static final String FROM = " from";
    private static final String BETWEEN = " is between";


    private record From(String from, int row, int col) {
    }

    private record Between(String firstNeighbour, String secondNeighbour) {
    }

    private record FinalLocation(int row, int col) {
    }

    private final Map<String, FinalLocation> finalLocationMap = new HashMap<>();
    private final Map<String, List<From>> fromAdjacencyMap = new HashMap<>();
    private final Map<String, List<Between>> betweenAdjacencyMap = new HashMap<>();

    private final List<String> inputData;

    public Day07(List<String> inputData) {
        super(DAY_NAME, DAY_NUMBER);
        this.inputData = inputData;
    }


    @Override
    protected void prepareData() {
        for (String inputLine : inputData) {
            if (inputLine.contains(IS_AT)) {
                String locationName = inputLine.split(" ")[0];
                String[] splitLine = inputLine.split(",");
                int row = Integer.parseInt(splitLine[0].replaceAll("\\D", ""));
                int col = Integer.parseInt(splitLine[1].replaceAll("\\D", ""));
                finalLocationMap.put(locationName, new FinalLocation(row, col));
            } else if (inputLine.contains(FROM)) {
                String[] names = inputLine.split(" ");
                String firstLocationName = names[0].strip();
                String secondLocationName = names[names.length - 1].strip();
                String[] values = names[2].split(",");
                int rowFrom = Integer.parseInt(values[0].strip());
                int colFrom = Integer.parseInt(values[1].strip());
                From firstLocationFrom = new From(secondLocationName, rowFrom, colFrom);
                fromAdjacencyMap.computeIfAbsent(firstLocationName, key -> new ArrayList<>())
                        .add(firstLocationFrom);
                From secondLocationFrom = new From(firstLocationName, -rowFrom, -colFrom);
                fromAdjacencyMap.computeIfAbsent(secondLocationName, key -> new ArrayList<>())
                        .add(secondLocationFrom);
            } else if (inputLine.contains(BETWEEN)) {
                String[] names = inputLine.split(" ");
                String locationName = names[0].strip();
                String firstBetween = names[3].strip();
                String secondBetween = names[5].strip();
                Between locationBetween = new Between(firstBetween, secondBetween);
                betweenAdjacencyMap.computeIfAbsent(locationName, key -> new ArrayList<>())
                        .add(locationBetween);
            }
        }
    }

    @Override
    protected String partOne() {
        while (true) {
            boolean anyFromUpdated = updateFromAdjacencyLocationMaps();
            boolean anyBetweenUpdated = updateBetweenAdjacencyLocationMaps();
            if (!anyFromUpdated && !anyBetweenUpdated) break;
        }

        FinalLocation shovelLocation = finalLocationMap.get(SHOVEL);
        return shovelLocation == null ? "null" : shovelLocation.row() + "," + shovelLocation.col();
    }


    private boolean updateFromAdjacencyLocationMaps() {
        int finalLocationsAtMethodStart = finalLocationMap.size();
        List<String> finalizedLocationNames = finalLocationMap.keySet().stream().toList();
        Queue<String> queue = new ArrayDeque<>();
        Set<String> visited = new HashSet<>();
        for (String name : finalizedLocationNames) {
            visited.add(name);
            queue.add(name);
        }
        while (!queue.isEmpty()) {
            String currentLocationName = queue.poll();
            FinalLocation currentFinalLocation = finalLocationMap.get(currentLocationName);
            List<From> currentLocationFromList = fromAdjacencyMap.get(currentLocationName);
            if (currentLocationFromList == null || currentLocationFromList.isEmpty()) continue;
            for (From currentFrom : currentLocationFromList) {
                boolean addedToMap = addFinalLocationForNeighbour(currentFinalLocation, currentFrom);
                if (addedToMap && visited.add(currentFrom.from())) {
                    queue.add(currentFrom.from());
                }
            }
        }
        return finalLocationMap.size() > finalLocationsAtMethodStart;
    }

    private boolean addFinalLocationForNeighbour(FinalLocation finalLocation, From from) {
        if (finalLocationMap.containsKey(from.from())) return false;
        int newLocationRow = finalLocation.row() - from.row();
        int newLocationCol = finalLocation.col() - from.col();
        FinalLocation newFinalLocation = new FinalLocation(newLocationRow, newLocationCol);
        finalLocationMap.put(from.from(), newFinalLocation);
        return true;
    }

    private boolean updateBetweenAdjacencyLocationMaps() {
        int finalLocationsAtMethodStart = finalLocationMap.size();
        betweenAdjacencyMap.forEach((locationName, betweenList) -> {
            for (Between currentBetween : betweenList) {
                checkThreeAndAddIfPossible(locationName, currentBetween);
            }
        });
        return finalLocationMap.size() > finalLocationsAtMethodStart;
    }

    private void checkThreeAndAddIfPossible(String locationName, Between currentBetween) {
        FinalLocation locationFinalLocation = finalLocationMap.get(locationName);
        FinalLocation firstNeighbourLocation = finalLocationMap.get(currentBetween.firstNeighbour());
        FinalLocation secondNeighbourLocation = finalLocationMap.get(currentBetween.secondNeighbour());

        if (locationFinalLocation == null && firstNeighbourLocation != null && secondNeighbourLocation != null) {
            finalLocationMap.put(locationName, getFinalLocationMidPoint(firstNeighbourLocation, secondNeighbourLocation));
        }
        if (locationFinalLocation != null && firstNeighbourLocation == null && secondNeighbourLocation != null) {
            finalLocationMap.put(locationName, getFinalLocationEdgeBetween(locationFinalLocation, secondNeighbourLocation));
        }
        if (locationFinalLocation != null && firstNeighbourLocation != null && secondNeighbourLocation == null) {
            finalLocationMap.put(locationName, getFinalLocationEdgeBetween(locationFinalLocation, firstNeighbourLocation));
        }
    }

    private FinalLocation getFinalLocationMidPoint(FinalLocation firstNeighbourLocation, FinalLocation neighbourLocation) {
        int newRow = (firstNeighbourLocation.row() + neighbourLocation.row()) / 2;
        int newCol = (firstNeighbourLocation.col() + neighbourLocation.col()) / 2;
        return new FinalLocation(newRow, newCol);
    }

    private FinalLocation getFinalLocationEdgeBetween(FinalLocation locationFinalLocation, FinalLocation neighbourLocation) {
        int newRow = 2 * locationFinalLocation.row() - neighbourLocation.row();
        int newCol = 2 * locationFinalLocation.col() - neighbourLocation.col();
        return new FinalLocation(newRow, newCol);
    }


    @Override
    protected String partTwo() {
        solvePartTwoWithSolver();

        FinalLocation xLocation = finalLocationMap.get(GIANT_X);
        return xLocation == null ? "null" : xLocation.row() + "," + xLocation.col();
    }

    private void solvePartTwoWithSolver() {

    }

}
