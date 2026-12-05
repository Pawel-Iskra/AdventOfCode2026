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
        prepareDayData();
        String partOneResult = partOne();
        printPartOneResult(partOneResult);
        return partOneResult;
    }

    public String solvePartTwo() {
        prepareDayData();
        String partTwoResult = partTwo();
        printPartTwoResult(partTwoResult);
        return partTwoResult;
    }

    public void solveDay() {
        prepareDayData();
        printPartOneResult(partOne());
        printPartTwoResult(partTwo());
    }


    private void prepareDayData() {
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
