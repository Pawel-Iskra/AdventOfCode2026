package solutions;

import java.util.*;


public class Day07 extends AbstractDay {

    private static final int DAY_NUMBER = 7;
    private static final String DAY_NAME = "Lava Flows";
    private static final String SHOVEL = "SHOVEL";
    private static final String GIANT_X = "X";
    private static final String AT = "at";
    private static final String FROM = "from";
    private static final String BETWEEN = "between";

    private final Map<String, List<LocationInfo>> locationInfoMap = new HashMap<>();
    private final Map<String, FinalLocation> finalLocationMap = new HashMap<>();
    private final Map<String, List<String>> fromAdjacencyMap = new HashMap<>();
    private final Map<String, List<String>> betweenAdjacencyMap = new HashMap<>();

    private final List<String> inputData;

    public Day07(List<String> inputData) {
        super(DAY_NAME, DAY_NUMBER);
        this.inputData = inputData;
    }


    private enum Placing {
        AT,
        FROM,
        BETWEEN
    }

    private record LocationInfo(Placing placing, List<String> parameters) {
    }

    private record FinalLocation(int row, int col) {
    }


    @Override
    protected void prepareData() {
        for (String inputLine : inputData) {
            if (inputLine.contains(AT)) {
                String locationName = inputLine.split(" ")[0];
                String[] splitLine = inputLine.split(",");
                int row = Integer.parseInt(splitLine[0].replaceAll("\\D", ""));
                int col = Integer.parseInt(splitLine[1].replaceAll("\\D", ""));
                FinalLocation finalLocation = new FinalLocation(row, col);
                finalLocationMap.put(locationName, finalLocation);
            } else if (inputLine.contains(FROM)) {
                String[] names = inputLine.split(" ");
                String firstLocationName = names[0].strip();
                String secondLocationName = names[names.length - 1].strip();
                String[] values = names[2].split(",");
                int rowFrom = Integer.parseInt(values[0]);
                int colFrom = Integer.parseInt(values[1]);
                LocationInfo firstLocationInfo = new LocationInfo(
                        Placing.FROM, List.of(String.valueOf(rowFrom), String.valueOf(colFrom), secondLocationName));
                List<LocationInfo> firstLocationInfoList = new ArrayList<>();
                firstLocationInfoList.add(firstLocationInfo);  //
                locationInfoMap.merge(firstLocationName, firstLocationInfoList,
                        (oldList, newList) -> {
                            oldList.addAll(newList);
                            return oldList;
                        });
                LocationInfo secondLocationInfo = new LocationInfo(
                        Placing.FROM, List.of(String.valueOf(-rowFrom), String.valueOf(-colFrom), firstLocationName));
                List<LocationInfo> secondLocationInfoList = new ArrayList<>();
                secondLocationInfoList.add(secondLocationInfo);
                locationInfoMap.merge(secondLocationName, secondLocationInfoList,
                        (oldList, newList) -> {
                            oldList.addAll(newList);
                            return oldList;
                        });
                List<String> nameList = new ArrayList<>();
                nameList.add(secondLocationName);
                fromAdjacencyMap.merge(firstLocationName, nameList,
                        (oldList, newList) -> {
                            oldList.addAll(newList);
                            return oldList;
                        });
                nameList = new ArrayList<>();
                nameList.add(firstLocationName);
                fromAdjacencyMap.merge(secondLocationName, nameList, (oldList, newList) -> {
                    oldList.addAll(newList);
                    return oldList;
                });
            } else if (inputLine.contains(BETWEEN)) {
                String[] names = inputLine.split(" ");
                String locationName = names[0].strip();
                String firstBetween = names[3].strip();
                String secondBetween = names[5].strip();
                LocationInfo locationInfo = new LocationInfo(Placing.BETWEEN, List.of(firstBetween, secondBetween));
                List<LocationInfo> locationInfoList = new ArrayList<>();
                locationInfoList.add(locationInfo);
                locationInfoMap.merge(locationName, locationInfoList,
                        (oldList, newList) -> {
                            oldList.addAll(newList);
                            return oldList;
                        });
                betweenAdjacencyMap.put(locationName, List.of(firstBetween, secondBetween));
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
        String result = null;
        FinalLocation shovelLocation = finalLocationMap.get(SHOVEL);
        if (shovelLocation != null) {
            result = shovelLocation.row() + "," + shovelLocation.col();
        }
        return result;
    }


    private boolean updateBetweenAdjacencyLocationMaps() {
        int finalLocationsAtMethodStart = finalLocationMap.size();
        List<String> finalizedLocationNameList = finalLocationMap.keySet().stream().toList();
        betweenAdjacencyMap.forEach((key, value) -> {
            if (!finalizedLocationNameList.contains(key)) {
                if (new HashSet<>(finalizedLocationNameList).containsAll(value)) {
                    finalLocationMap.put(key, calculateBetween(value));
                }
            }
        });
        return finalLocationMap.size() > finalLocationsAtMethodStart;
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
            List<String> neighbours = fromAdjacencyMap.get(currentLocationName);
            if (neighbours == null) continue;
            for (String neighbour : neighbours) {
                addFinalLocationFromNeighbour(neighbour, currentLocationName, currentFinalLocation);
                if (visited.add(neighbour)) {
                    queue.add(neighbour);
                }
            }

        }
        return finalLocationMap.size() > finalLocationsAtMethodStart;
    }

    private FinalLocation calculateBetween(List<String> betweenValues) {
        FinalLocation firstLocation = finalLocationMap.get(betweenValues.getFirst());
        FinalLocation secondLocation = finalLocationMap.get(betweenValues.getLast());
        int row = (firstLocation.row() + secondLocation.row()) / 2;
        int col = (firstLocation.col() + secondLocation.col()) / 2;
        return new FinalLocation(row, col);
    }

    private void addFinalLocationFromNeighbour(String locationNameToAdd, String alreadyFinalizedLocationName, FinalLocation finalizedLocation) {
        if (finalLocationMap.containsKey(locationNameToAdd)) return;
        LocationInfo locationInfo = locationInfoMap.get(locationNameToAdd)
                .stream()
                .filter(currentLocationInfo -> currentLocationInfo.parameters().contains(alreadyFinalizedLocationName))
                .toList()
                .getFirst();
        int row = finalizedLocation.row() + Integer.parseInt(locationInfo.parameters().getFirst());
        int col = finalizedLocation.col() + Integer.parseInt(locationInfo.parameters().get(1));
        finalLocationMap.put(locationNameToAdd, new FinalLocation(row, col));
    }


    @Override
    protected String partTwo() {
        // TODO: solution ?

        String result = null;
        FinalLocation xLocation = finalLocationMap.get(GIANT_X);
        if (xLocation != null) {
            result = xLocation.row() + "," + xLocation.col();
        }
        return result;
    }


}
