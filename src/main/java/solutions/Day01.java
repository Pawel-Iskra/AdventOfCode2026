package solutions;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Day01 extends AbstractDay {

    private static final int DAY_NUMBER = 1;
    private static final String DAY_NAME = "Dusty Shed";

    private final Map<Integer, Integer> idsAppearanceMap = new HashMap<>();
    private final List<Integer> idsSortedByAppearance = new ArrayList<>();

    private final List<String> inputData;

    public Day01(List<String> inputData) {
        super(DAY_NAME, DAY_NUMBER);
        this.inputData = inputData;
    }


    @Override
    protected void prepareData() {
        for (String line : inputData) {
            int id = Integer.parseInt(line.strip());
            idsAppearanceMap.computeIfPresent(id, (key, oldValue) -> oldValue + 1);
            idsAppearanceMap.putIfAbsent(id, 1);
            // idsAppearanceMap.merge(id, 1, Integer::sum);
        }
        idsSortedByAppearance.addAll(idsAppearanceMap.entrySet()
                .stream()
                .sorted(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .toList());
    }

    @Override
    protected String partOne() {
        int size = idsSortedByAppearance.size();
        return String.valueOf(idsSortedByAppearance.get(size - 1) *
                idsSortedByAppearance.get(size - 2) *
                idsSortedByAppearance.get(size - 3));
    }

    @Override
    protected String partTwo() {
        return String.valueOf(idsSortedByAppearance.get(0) *
                idsSortedByAppearance.get(1) *
                idsSortedByAppearance.get(2));
    }
}
