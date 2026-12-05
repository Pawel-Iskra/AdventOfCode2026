package solutions;

public abstract class AbstractDay {

    private final String dayName;
    private final int dayNumber;
    private boolean isDataPrepared;

    protected AbstractDay(String dayName, int dayNumber) {
        this.dayName = dayName;
        this.dayNumber = dayNumber;
        this.isDataPrepared = false;
    }

    protected abstract void prepareData();

    protected abstract String partOne();

    protected abstract String partTwo();


    public String solvePartOne() {
        prepareClassData();
        String partOneResult = partOne();
        printPartOneResult(partOneResult);
        return partOneResult;
    }

    public String solvePartTwo() {
        prepareClassData();
        String partTwoResult = partTwo();
        printPartTwoResult(partTwoResult);
        return partTwoResult;
    }

    public void solveDay() {
        prepareClassData();
        printPartOneResult(partOne());
        printPartTwoResult(partTwo());
    }


    private void prepareClassData() {
        if (isDataPrepared) return;
        prepareData();
        isDataPrepared = true;
    }

    private void printPartOneResult(String result) {
        System.out.println("Day %d: %s : Part I = %s".formatted(dayNumber, dayName, result));
    }

    private void printPartTwoResult(String result) {
        System.out.println("Day %d: %s : Part II = %s".formatted(dayNumber, dayName, result));
    }
}
