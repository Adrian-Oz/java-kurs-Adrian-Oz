package sales;


import com.fasterxml.jackson.databind.JsonNode;
import lombok.Getter;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;

import com.fasterxml.jackson.core.type.TypeReference;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;

import java.util.stream.Stream;

public class SalesLoader {

    @Getter
    private static int loadedCount;
    @Getter
    private static int skippedCount;

    public static void setLoadedCount(int loadedCount) {
        SalesLoader.loadedCount = loadedCount;
    }

    public static void setSkippedCount(int skippedCount) {
        SalesLoader.skippedCount = skippedCount;
    }

    static void writeError(int rowNumber, String reason, String line) {
        System.err.printf("Invalid line %d: %s reason: %s%n", rowNumber, line, reason);
    }

    static Optional<Sale> parseLine(String line, int lineNumber) {
        String[] fields = line.split(",");
        if (line.isBlank()) {
            setSkippedCount(getSkippedCount() + 1);
            writeError(lineNumber, "Empty line", line);
            return Optional.empty();
        }
        if (fields.length != 6) {
            setSkippedCount(getSkippedCount() + 1);
            writeError(lineNumber, "Missing field", line);
            return Optional.empty();
        }
        try {
            return Optional.of(new Sale(
                    LocalDate.parse(fields[0].trim()),
                    Integer.parseInt(fields[1].trim()),
                    fields[2].trim(),
                    fields[3].trim(),
                    Integer.parseInt(fields[4].trim()),
                    new BigDecimal(fields[5])

            ));
        } catch (NumberFormatException | DateTimeParseException e) {
            setSkippedCount(getSkippedCount() + 1);
            writeError(lineNumber, "Wrong number or date format", line);
            return Optional.empty();
        }

    }


    public static List<Sale> load(Path file) throws IOException {
        setLoadedCount(0);
        setSkippedCount(0);
        List<Sale> sales = new ArrayList<>();

        try (Stream<String> lines = Files.lines(file).skip(1)) {
            Iterator<String> iterator = lines.iterator();
            int lineNumber = 1;
            while (iterator.hasNext()) {
                lineNumber++;
                String line = iterator.next();
                Optional<Sale> sale = parseLine(line, lineNumber);
                sale.ifPresent(s -> {
                    setLoadedCount(getLoadedCount() + 1);
                    sales.add(s);
                });
            }
            return List.copyOf(sales);


        }
    }

    public static List<Sale> readFromApiResponse(Path file) throws IOException {
        JsonNode root = ReportProcessor.mapper.readTree(file.toFile());
        if (!root.path("status").asText().equals("ok")) {
            throw new IllegalStateException();
        }
        JsonNode sales = root.path("data").path("sales");
        return ReportProcessor.mapper.convertValue(
                sales,
                new TypeReference<List<Sale>>() {
                });

    }

}
