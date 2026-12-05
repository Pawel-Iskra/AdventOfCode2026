package solutions;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Day01 extends AbstractDay {

    private static final int DAY_NUMBER = 1;
    private static final String DAY_NAME = "Dusty Shed";

    private final Map<Integer, Integer> IDS_APPEARANCE_MAP = new HashMap<>();
    private final List<Integer> IDS_SORTED_BY_APPEARANCE = new ArrayList<>();

    private final List<String> inputData;


    public Day01(List<String> inputData) {
        super(DAY_NAME, DAY_NUMBER);
        this.inputData = inputData;
    }


    @Override
    protected void prepareData() {
        inputData.stream()
                .map(line -> Integer.parseInt(line.strip()))
                .forEach(id -> IDS_APPEARANCE_MAP.merge(
                        id, 1, (oldValue, newValue) -> oldValue + 1)
                );
        IDS_SORTED_BY_APPEARANCE.addAll(IDS_APPEARANCE_MAP.entrySet()
                .stream()
                .sorted(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .toList());

//        System.out.println("ID_APPEARANCE_MAP = " + ID_APPEARANCE_MAP);
//        System.out.println("ID_SORTED_BY_APPEARANCE = " + ID_SORTED_BY_APPEARANCE);
    }

    @Override
    protected String partOne() {
        int size = IDS_SORTED_BY_APPEARANCE.size();
        return String.valueOf(IDS_SORTED_BY_APPEARANCE.get(size - 1) *
                IDS_SORTED_BY_APPEARANCE.get(size - 2) *
                IDS_SORTED_BY_APPEARANCE.get(size - 3));
    }

    @Override
    protected String partTwo() {
        return String.valueOf(IDS_SORTED_BY_APPEARANCE.get(0) *
                IDS_SORTED_BY_APPEARANCE.get(1) *
                IDS_SORTED_BY_APPEARANCE.get(2));
    }
}
