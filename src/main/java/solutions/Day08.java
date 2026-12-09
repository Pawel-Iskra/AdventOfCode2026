package solutions;

import java.util.List;


public class Day08 extends AbstractDay {

    private static final int DAY_NUMBER = 8;
    private static final String DAY_NAME = "Word Pass";
    private static final String SEED = "Seed";
    private static final String PASSWORD_START = "Password start";
    private static final String PASSWORD_LENGTH = "Password length";
    private static final long ADD_TO_PASSWORD_START = 100_000_000_000_000L;

    private String seed;
    private int passwordStart;
    private int passwordLength;

    private final List<String> inputData;

    public Day08(List<String> inputData) {
        super(DAY_NAME, DAY_NUMBER);
        this.inputData = inputData;
    }


    @Override
    protected void prepareData() {
        for (String line : inputData) {
            String[] lineParts = line.split(":");
            String name = lineParts[0];
            String value = lineParts[1].strip();
            switch (name) {
                case SEED -> seed = value;
                case PASSWORD_START -> passwordStart = Integer.parseInt(value);
                case PASSWORD_LENGTH -> passwordLength = Integer.parseInt(value);
            }
        }
    }


    @Override
    protected String partOne() {
        String extendedSeed = extendSeedWithStringExtensionAlgorithm();
        return extendedSeed.substring(passwordStart - 1, passwordStart - 1 + passwordLength);
    }

    /*
        On each step N (starting with N=1), find the N letters that start from the Nth letter in the string,
        and copy those letters in the reverse order to the end of the string.
        So, step 1 would use just the first letter of the string,
        step 2 would use the 2 letters starting with the 2nd letter in the string,
        step 3 would use the 3 letters starting with the 3rd letter in the string, and so on.
    */
    private String extendSeedWithStringExtensionAlgorithm() {
        int n = 1;
        int lengthNeeded = passwordStart + passwordLength;
        StringBuilder seedBuilder = new StringBuilder(seed);
        while (seedBuilder.length() < lengthNeeded) {
            StringBuilder helper = new StringBuilder(seedBuilder.substring(n - 1, 2 * n - 1));
            helper.reverse();
            seedBuilder.append(helper);
            n++;
        }
        return seedBuilder.toString();
    }


    @Override
    protected String partTwo() {
        long positionStart = ADD_TO_PASSWORD_START + passwordStart;
        long positionEnd = positionStart + passwordLength;
        StringBuilder passwordBuilder = new StringBuilder();
        for (long i = positionStart; i < positionEnd; i++) {
            passwordBuilder.append(getCharFormPositionInExtendedSeed(i));
        }
        return passwordBuilder.toString();
    }


    private char getCharFormPositionInExtendedSeed(long position) {
        long seedLength = seed.length();
        long sourcePosition = position;
        while (sourcePosition > seedLength) {
            long steps = 1;
            long stringLengthAfterSteps = seedLength + steps;
            while (sourcePosition > stringLengthAfterSteps) {
                steps++;
                stringLengthAfterSteps += steps;
            }
            // all added chars after steps = (steps^2 + steps) / 2 ==> (steps * (steps+1) / 2)
            long lengthAfterPreviousStep = seedLength + ((steps - 1) * steps) / 2;
            long positionInBlock = sourcePosition - lengthAfterPreviousStep;
            // sourcePosition +  positionInBlock = 2*N :)
            sourcePosition = 2 * steps - positionInBlock;
        }
        return seed.charAt((int) sourcePosition - 1);
    }

}
