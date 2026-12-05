package solutions;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;

public final class InputReader {


    public static List<String> getInputLines(String pathToFile) {
        try (FileReader fileReader = new FileReader(pathToFile);
             BufferedReader bufferedReader = new BufferedReader(fileReader)) {
            return bufferedReader.lines().toList();
        } catch (IOException exception) {
            throw new UncheckedIOException("Cannot read input file:" + pathToFile, exception);
        }
    }

    private InputReader() {
    }
}
