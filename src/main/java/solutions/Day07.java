package solutions;

import com.microsoft.z3.*;
// Z3-> microsoft smt solver

import java.util.*;


public class Day07 extends AbstractDay {

    private static final int DAY_NUMBER = 7;
    private static final String DAY_NAME = "Lava Flows";
    private static final String SHOVEL = "SHOVEL";
    private static final String GIANT_X = "X";
    private static final String IS_AT = " is at";
    private static final String FROM = " from";
    private static final String BETWEEN = " is between";


    private record From(String neighbourFrom, int row, int col) {
    }

    private record Between(String firstNeighbourName, String secondNeighbourName) {
    }

    private record FinalLocation(int row, int col) {
    }

    private final Map<String, FinalLocation> allFinalLocationsMap = new HashMap<>();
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
                int row = Integer.parseInt(splitLine[0].replaceAll("[a-zA-z ]", ""));
                int col = Integer.parseInt(splitLine[1].replaceAll("[a-zA-z ]", ""));
                FinalLocation finalLocation = new FinalLocation(row, col);
                allFinalLocationsMap.put(locationName, finalLocation);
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
            boolean anyFromUpdated = addLocationsBasedOnFromAdjacencyMap();
            boolean anyBetweenUpdated = addLocationsBasedOnBetweenAdjacencyMap();
            if (!anyFromUpdated && !anyBetweenUpdated) break;
        }
        FinalLocation shovelLocation = allFinalLocationsMap.get(SHOVEL);
        return shovelLocation == null ? "null" : shovelLocation.row() + "," + shovelLocation.col();
    }


    private boolean addLocationsBasedOnFromAdjacencyMap() {
        int finalLocationsAtMethodStart = allFinalLocationsMap.size();
        List<String> finalizedLocationNames = allFinalLocationsMap.keySet().stream().toList();
        Queue<String> queue = new ArrayDeque<>();
        Set<String> visited = new HashSet<>();
        for (String name : finalizedLocationNames) {
            visited.add(name);
            queue.add(name);
        }
        while (!queue.isEmpty()) {
            String currentLocationName = queue.poll();
            FinalLocation currentFinalLocation = allFinalLocationsMap.get(currentLocationName);
            List<From> currentLocationFromList = fromAdjacencyMap.get(currentLocationName);
            if (currentLocationFromList == null || currentLocationFromList.isEmpty()) continue;
            for (From currentFrom : currentLocationFromList) {
                boolean addedToMap = addNewLocationToFinalLocationsMap(
                        currentFrom.neighbourFrom(),
                        getFinalLocationForNeighbour(currentFinalLocation, currentFrom)
                );
                if (addedToMap && visited.add(currentFrom.neighbourFrom())) {
                    queue.add(currentFrom.neighbourFrom());
                }
            }
        }
        return allFinalLocationsMap.size() > finalLocationsAtMethodStart;
    }

    private FinalLocation getFinalLocationForNeighbour(FinalLocation finalLocation, From from) {
        int newLocationRow = finalLocation.row() - from.row();
        int newLocationCol = finalLocation.col() - from.col();
        return new FinalLocation(newLocationRow, newLocationCol);
    }

    private boolean addNewLocationToFinalLocationsMap(String locationNameToAdd, FinalLocation finalLocationToAdd) {
        logForConflict(locationNameToAdd, finalLocationToAdd);
        return allFinalLocationsMap.putIfAbsent(locationNameToAdd, finalLocationToAdd) == null;
    }

    private void logForConflict(String locationNameToAdd, FinalLocation newFinalLocation) {
        if (allFinalLocationsMap.containsKey(locationNameToAdd)) {
            FinalLocation existingFinalLocation = allFinalLocationsMap.get(locationNameToAdd);
            if (!existingFinalLocation.equals(newFinalLocation)) {
                System.out.println("Conflict for name = %s, existing = %s, newCalculated = %s"
                        .formatted(locationNameToAdd, existingFinalLocation, newFinalLocation));
            }
        }
    }

    private boolean addLocationsBasedOnBetweenAdjacencyMap() {
        int finalLocationsAtMethodStart = allFinalLocationsMap.size();
        betweenAdjacencyMap.forEach((locationName, betweenList) -> {
            for (Between currentBetween : betweenList) {
                checkThreeAndAddIfPossible(locationName, currentBetween);
            }
        });
        return allFinalLocationsMap.size() > finalLocationsAtMethodStart;
    }

    private void checkThreeAndAddIfPossible(String middleLocationName, Between currentBetween) {
        FinalLocation middleLocation = allFinalLocationsMap.get(middleLocationName);
        FinalLocation firstLocation = allFinalLocationsMap.get(currentBetween.firstNeighbourName());
        FinalLocation secondLocation = allFinalLocationsMap.get(currentBetween.secondNeighbourName());

        if (middleLocation == null && firstLocation != null && secondLocation != null) {
            addNewLocationToFinalLocationsMap(
                    middleLocationName,
                    getFinalLocationMidPointBetween(firstLocation, secondLocation)
            );
        }
        if (middleLocation != null && firstLocation == null && secondLocation != null) {
            addNewLocationToFinalLocationsMap(
                    currentBetween.firstNeighbourName(),
                    getFinalLocationEdgeBetween(middleLocation, secondLocation)
            );
        }
        if (middleLocation != null && firstLocation != null && secondLocation == null) {
            addNewLocationToFinalLocationsMap(
                    currentBetween.secondNeighbourName(),
                    getFinalLocationEdgeBetween(middleLocation, firstLocation)
            );
        }
    }

    private FinalLocation getFinalLocationMidPointBetween(FinalLocation firstNeighbourLocation, FinalLocation secondNeighbourLocation) {
        int newRow = (firstNeighbourLocation.row() + secondNeighbourLocation.row()) / 2;
        int newCol = (firstNeighbourLocation.col() + secondNeighbourLocation.col()) / 2;
        return new FinalLocation(newRow, newCol);
    }

    private FinalLocation getFinalLocationEdgeBetween(FinalLocation locationFinalLocation, FinalLocation neighbourLocation) {
        int newRow = 2 * locationFinalLocation.row() - neighbourLocation.row();
        int newCol = 2 * locationFinalLocation.col() - neighbourLocation.col();
        return new FinalLocation(newRow, newCol);
    }


    @Override
    protected String partTwo() {
        String[] xCoordsFromSolver = solvePartTwoWithZ3Solver(GIANT_X);
        return xCoordsFromSolver[0] + "," + xCoordsFromSolver[1];
    }


    private String[] solvePartTwoWithZ3Solver(String locationToFind) {
        try (Context context = new Context()) {
            Solver solver = context.mkSolver();
            Map<String, RealExpr[]> contextCoordinatesMap = new HashMap<>();
            RealExpr[] coordinatesToFind = getContextCoordinates(context, locationToFind, contextCoordinatesMap);
            // IS AT constraints
            allFinalLocationsMap.forEach((locationName, finalLocation) -> {
                RealExpr[] coords = getContextCoordinates(context, locationName, contextCoordinatesMap);
                solver.add(
                        context.mkEq(coords[0], context.mkReal(finalLocation.row())),
                        context.mkEq(coords[1], context.mkReal(finalLocation.col()))
                );
            });
            // IS FROM constraints
            fromAdjacencyMap.forEach((locationName, fromList) -> {
                for (From currentFrom : fromList) {
                    RealExpr[] current = getContextCoordinates(context, locationName, contextCoordinatesMap);
                    RealExpr[] neighbour = getContextCoordinates(context, currentFrom.neighbourFrom(), contextCoordinatesMap);
                    solver.add(
                            context.mkEq(current[0], context.mkAdd(neighbour[0], context.mkReal(currentFrom.row()))),
                            context.mkEq(current[1], context.mkAdd(neighbour[1], context.mkReal(currentFrom.col())))
                    );
                }
            });
            // IS BETWEEN constraints
            betweenAdjacencyMap.forEach((locationName, betweenList) -> {
                RealExpr[] middle = getContextCoordinates(context, locationName, contextCoordinatesMap);
                for (Between between : betweenList) {
                    RealExpr[] first = getContextCoordinates(context, between.firstNeighbourName(), contextCoordinatesMap);
                    RealExpr[] second = getContextCoordinates(context, between.secondNeighbourName(), contextCoordinatesMap);
                    solver.add(
                            context.mkEq(middle[0], context.mkDiv(context.mkAdd(first[0], second[0]), context.mkReal(2))),
                            context.mkEq(middle[1], context.mkDiv(context.mkAdd(first[1], second[1]), context.mkReal(2)))
                    );
                }
            });
            Status status = solver.check();
            if (status == Status.SATISFIABLE) {
                Model model = solver.getModel();
//                System.out.println("(model.eval(coordinatesToFind[0], true)).getClass() = " + (model.eval(coordinatesToFind[0], true)).getClass());
                return new String[]{
                        String.valueOf(model.eval(coordinatesToFind[0], true)),
                        String.valueOf(model.eval(coordinatesToFind[1], true))
                };
            }
            System.out.println(("Z3 solver status: " + status));
            return new String[]{};
        }
    }

    private RealExpr[] getContextCoordinates(Context context, String locationName, Map<String, RealExpr[]> contextLocationsMap) {
        return contextLocationsMap.computeIfAbsent(locationName, name -> new RealExpr[]{
                context.mkRealConst(name + "_row"),
                context.mkRealConst(name + "_col")
        });
    }

}
