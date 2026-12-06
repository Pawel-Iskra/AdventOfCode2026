package solutions;

import java.util.*;

public class Day05 extends AbstractDay {

    private record Button(String name, List<Integer> values) {
    }

    private static final int DAY_NUMBER = 5;
    private static final String DAY_NAME = "Rhythmic Factory";
    private static final int SCREEN_LIMIT = 9999;

    private final List<Button> buttonList = new ArrayList<>();
    private final List<String> inputData;

    public Day05(List<String> inputData) {
        super(DAY_NAME, DAY_NUMBER);
        this.inputData = inputData;
    }


    @Override
    protected void prepareData() {
        String[] buttonsFromInput = inputData.getFirst().strip().split(" ");
        for (String current : buttonsFromInput) {
            if (current.contains("*")) {
                buttonList.add(new Button("multiply", List.of(
                        Integer.parseInt(current.replaceAll("\\D", ""))
                )));
            } else if (current.contains("/")) {
                buttonList.add(new Button("divide", List.of(
                        Integer.parseInt(current.replaceAll("\\D", ""))
                )));
            } else if (current.contains("->")) {
                buttonList.add(new Button("replace", List.of(
                        Integer.parseInt(current.replaceAll("\\D", "").substring(0, 1)),
                        Integer.parseInt(current.replaceAll("\\D", "").substring(1, 2))
                )));
            } else if (current.contains("oct")) {
                buttonList.add(new Button("oct", Collections.emptyList()));
            } else if (current.contains("bksp")) {
                buttonList.add(new Button("bksp", Collections.emptyList()));
            } else {
                buttonList.add(new Button("append", List.of(
                        Integer.parseInt(current.replaceAll("\\D", ""))
                )));
            }
        }
    }

    @Override
    protected String partOne() {
        int maxPresses = 3;
        int buttons = buttonList.size();
        List<List<List<Integer>>> buttonCombinations = new ArrayList<>();
        for (int i = 1; i <= maxPresses; i++) {
            buttonCombinations.add(getAllButtonPressCombinations(buttons, i));
        }

//        System.out.println("buttonCombinations = ");
//        for (int i = 0; i < buttonCombinations.size(); i++) {
//            System.out.println((i + 1) + " presses: " + buttonCombinations.get(i));
//        }

        Set<Integer> allResults = new HashSet<>();
        for (int i = 0; i < maxPresses; i++) {
            List<List<Integer>> combinationsForPressAmount = buttonCombinations.get(i);
            Set<Integer> results = performOperationsForPressCombination(combinationsForPressAmount, buttonList);
            allResults.addAll(results);
        }
        int sum = allResults.stream()
                .mapToInt(Integer::intValue)
                .sum();
        return String.valueOf(sum);
    }

    @Override
    protected String partTwo() {
        Set<Integer> resultInts = new HashSet<>();
        resultInts.add(0);
        while (true) {
            Set<Integer> newResult = pressEachButtonForEachCurrentResultAndGetResults(resultInts);
            if (newResult.size() == resultInts.size()) break;
            resultInts = newResult;
        }
        int sum = resultInts.stream()
                .mapToInt(Integer::intValue)
                .sum();
        return String.valueOf(sum);
    }


    private List<List<Integer>> getAllButtonPressCombinations(int buttons, int pressAmount) {
        List<List<Integer>> result = new ArrayList<>();
        int total = Math.powExact(buttons, pressAmount);
        for (int i = 0; i < total; i++) {
            List<Integer> combination = new ArrayList<>();
            int currentNumberToConvert = i;
            for (int j = 0; j < pressAmount; j++) {
                combination.add(currentNumberToConvert % buttons);
                currentNumberToConvert /= buttons;
            }
            result.add(combination);
        }
        return result;
    }

    private Set<Integer> performOperationsForPressCombination(List<List<Integer>> pressCombinations, List<Button> buttonList) {
        Set<Integer> results = new HashSet<>();
        for (List<Integer> currentButtonCombination : pressCombinations) {
            int result = 0;
            for (int currentButtonIndex : currentButtonCombination) {
                int newResult = performOnePress(result, buttonList.get(currentButtonIndex));
                if (newResult > SCREEN_LIMIT) continue;
                result = newResult;
            }
            results.add(result);
        }
        return results;
    }

    private Set<Integer> pressEachButtonForEachCurrentResultAndGetResults(Set<Integer> resultInts) {
        Set<Integer> newResult = new HashSet<>(resultInts);
        for (int current : resultInts) {
            for (Button button : buttonList) {
                if (performOnePress(current, button) > SCREEN_LIMIT) continue;
                newResult.add(performOnePress(current, button));
            }
        }
        return newResult;
    }

    private int performOnePress(int currentResult, Button button) {
        String buttonName = button.name();
        return switch (buttonName) {
            case "multiply" -> multiply(currentResult, button.values().getFirst());
            case "divide" -> divide(currentResult, button.values().getFirst());
            case "replace" -> replace(currentResult, button.values().getFirst(), button.values().getLast());
            case "oct" -> oct(currentResult);
            case "bksp" -> bksp(currentResult);
            case "append" -> append(currentResult, button.values().getFirst());
            default -> throw new IllegalArgumentException("not known operator");
        };
    }

    private int append(int current, int value) {
        if (current == 0) return value;
        else return Integer.parseInt(String.valueOf(current) + value);
    }

    private int multiply(int current, int value) {
        return current * value;
    }

    private int divide(int current, int value) {
        return current / value;
    }

    private int replace(int current, int from, int to) {
        String currentStr = String.valueOf(current);
        String fromStr = String.valueOf(from);
        String toStr = String.valueOf(to);
        return Integer.parseInt(currentStr.replaceAll(fromStr, toStr));
    }

    private int oct(int current) {
        return Integer.parseInt(Integer.toOctalString(current));
    }

    private int bksp(int current) {
        if (current < 10) return 0;
        String currentStr = String.valueOf(current);
        return Integer.parseInt(currentStr.substring(0, currentStr.length() - 1));
    }

}
