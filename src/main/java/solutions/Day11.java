package solutions;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;


public class Day11 extends AbstractDay {

    private static final int DAY_NUMBER = 11;
    private static final String DAY_NAME = "Sprawling Warehouse";
    private static final long ITEM_NUMBER_2026 = 2026;
    private static final String PLUS = "+";
    private static final String MINUS = "-";
    private static final String MORE = ">";
    private static final String LESS = "<";
    private static final String IF_ACC = " if acc";

    private final List<Instruction> instructions = new ArrayList<>();
    private final List<String> inputData;

    public Day11(List<String> inputData) {
        super(DAY_NAME, DAY_NUMBER);
        this.inputData = inputData;
    }

    private enum Operation {
        ADD, SUBTRACT
    }

    private record Instruction(Operation operation, boolean isConditional, List<String> params) {
    }

    private record State(long min, long max, long a, long b) {
    }  // acc = a * input + b  &&  a= -1 v 1  &&  input >= min && input <= max

    private record Range(long min, long max) {
    }


    @Override
    protected void prepareData() {
        for (String line : inputData) {
            String[] parts = line.split(" ");
            Operation operation = PLUS.equals(parts[3])
                    ? Operation.ADD
                    : Operation.SUBTRACT;
            boolean isConditional = line.contains(IF_ACC);

            List<String> params = isConditional
                    ? List.of(operation == Operation.ADD ? parts[4] : parts[2], parts[7], parts[8].strip())
                    : List.of(operation == Operation.ADD ? parts[4] : parts[2].strip());

            instructions.add(new Instruction(operation, isConditional, params));
        }
    }

    @Override
    protected String partOne() {
        long acc = ITEM_NUMBER_2026;
        for (Instruction instruction : instructions) {
            acc = performOneInstruction(acc, instruction);
        }
        return String.valueOf(acc);
    }


    private long performOneInstruction(long currentAcc, Instruction instruction) {
        List<String> params = instruction.params();
        Operation operation = instruction.operation();
        long valueToOperate = Long.parseLong(params.getFirst());
        if (instruction.isConditional()) {
            long valueToCompare = Long.parseLong(params.getLast());
            String comparator = params.get(1);
            boolean condition = MORE.equals(comparator)
                    ? currentAcc > valueToCompare
                    : currentAcc < valueToCompare;
            if (!condition) return currentAcc;
        }
        return switch (operation) {
            case ADD -> currentAcc + valueToOperate;
            case SUBTRACT -> valueToOperate - currentAcc;
        };
    }


    @Override
    protected String partTwo() {
        List<Range> resultRanges = new ArrayList<>();
        resultRanges.add(new Range(ITEM_NUMBER_2026, ITEM_NUMBER_2026));
        for (int i = instructions.size() - 1; i >= 0; i--) {
            resultRanges = reverseInstruction(resultRanges, instructions.get(i));
        }

        long result = 0;
        for (Range range : resultRanges) {
            result += range.max() - range.min() + 1;
        }
        return String.valueOf(result);
    }


    private List<Range> reverseInstruction(List<Range> targets, Instruction instruction) {
        long valueToOperate = Long.parseLong(instruction.params().getFirst());
        if (!instruction.isConditional()) {
            return mergeRanges(targets.stream()
                    .map(targetRange -> instruction.operation() == Operation.ADD
                            ? new Range(targetRange.min() - valueToOperate, targetRange.max() - valueToOperate)
                            : new Range(valueToOperate - targetRange.max(), valueToOperate - targetRange.min()))
                    .toList());
        }
        long conditionValue = Long.parseLong(instruction.params().getLast());
        String comparator = instruction.params().get(1);
        boolean isLessThan = LESS.equals(comparator);
        List<Range> resultRangeList = new ArrayList<>();
        for (Range targetRange : targets) {
            Range reversedRange = instruction.operation() == Operation.ADD
                    ? new Range(targetRange.min() - valueToOperate, targetRange.max() - valueToOperate) // reverse +
                    : new Range(valueToOperate - targetRange.max(), valueToOperate - targetRange.min()); // reverse -
            Range conditionTrueRange = isLessThan
                    ? new Range(Long.MIN_VALUE, conditionValue - 1) // <
                    : new Range(conditionValue + 1, Long.MAX_VALUE); // >
            addIntersection(resultRangeList, reversedRange, conditionTrueRange);

            Range conditionFalseRange = isLessThan
                    ? new Range(conditionValue, Long.MAX_VALUE) // <
                    : new Range(Long.MIN_VALUE, conditionValue); // >
            addIntersection(resultRangeList, targetRange, conditionFalseRange);
        }
        return mergeRanges(resultRangeList);
    }

    private void addIntersection(List<Range> resultList, Range first, Range second) {
        long min = Math.max(first.min(), second.min());
        long max = Math.min(first.max(), second.max());
        if (min <= max) {
            resultList.add(new Range(min, max));
        }
    }

    private List<Range> mergeRanges(List<Range> ranges) {
        List<Range> sortedByMinRanges = ranges.stream()
                .sorted(Comparator.comparingLong(Range::min))
                .toList();
        List<Range> mergedRanges = new ArrayList<>();
        long currentMin = sortedByMinRanges.getFirst().min();
        long currentMax = sortedByMinRanges.getFirst().max();
        for (int i = 1; i < sortedByMinRanges.size(); i++) {
            Range nextRange = sortedByMinRanges.get(i);
            if (currentMax == Long.MAX_VALUE || nextRange.min() <= currentMax + 1) {
                currentMax = Math.max(currentMax, nextRange.max());
            } else {
                mergedRanges.add(new Range(currentMin, currentMax));
                currentMin = nextRange.min();
                currentMax = nextRange.max();
            }
        }
        mergedRanges.add(new Range(currentMin, currentMax));
        return mergedRanges;
    }


    // OOM for big entry....
//    @Override
//    protected String partTwo() {
//        State initialState = new State(Long.MIN_VALUE, Long.MAX_VALUE, 1, 0);
//        List<State> currentStates = new ArrayList<>();
//        currentStates.add(initialState);
//        for (Instruction instruction : instructions) {
//            List<State> nextStates = new ArrayList<>();
//            for (State state : currentStates) {
//                nextStates.addAll(applyInstructionAndGetResultStates(state, instruction));
//            }
//            currentStates = nextStates;
//        }
//        Set<Long> results = new HashSet<>();
//        for (State state : currentStates) {
//            List<Long> currentResult = getResultsFromState(ITEM_NUMBER_2026, state);
//            results.addAll(currentResult);
//        }
//        List<Long> resultList = new ArrayList<>(results);
//        Collections.sort(resultList);
//        System.out.println("resultList = " + resultList);
//        return String.valueOf(results.size());
//    }


    private List<Long> getResultsFromState(long numberToFind, State state) {
        List<Long> result = new ArrayList<>();
        long input = ((numberToFind - state.b()) / state.a());
        if (input >= state.min() && input <= state.max()) {
            result.add(input);
        }
        return result;
    }


    private List<State> applyInstructionAndGetResultStates(State state, Instruction instruction) {
        List<String> params = instruction.params();
        Operation operation = instruction.operation();
        boolean isConditional = instruction.isConditional();
        long valueToOperate = Long.parseLong(params.getFirst());
        long stateA = state.a();
        long stateB = state.b();
        long stateMin = state.min();
        long stateMax = state.max();
        long newA = operation == Operation.ADD ? stateA : -stateA;
        long newB = operation == Operation.ADD ? stateB + valueToOperate : valueToOperate - stateB;

        if (!isConditional) {
            return List.of(new State(stateMin, stateMax, newA, newB));
        }

        List<State> resultStates = new ArrayList<>();
        long valueToCompare = Long.parseLong(params.getLast());
        long border = (valueToCompare - stateB) / stateA;
        String comparator = params.get(1);
        boolean inputLessThan = (stateA == 1) == LESS.equals(comparator);
        State newState;
        if (inputLessThan) {
            newState = new State(stateMin, Math.min(stateMax, border - 1), newA, newB);
            if (isRangeNotEmpty(newState)) resultStates.add(newState);
            newState = new State(Math.max(border, stateMin), stateMax, stateA, stateB);
        } else {
            newState = new State(Math.max(border + 1, stateMin), stateMax, newA, newB);
            if (isRangeNotEmpty(newState)) resultStates.add(newState);
            newState = new State(stateMin, Math.min(border, stateMax), stateA, stateB);
        }
        if (isRangeNotEmpty(newState)) resultStates.add(newState);
        return resultStates;
    }

    private boolean isRangeNotEmpty(State state) {
        return state.min() <= state.max();
    }

}
