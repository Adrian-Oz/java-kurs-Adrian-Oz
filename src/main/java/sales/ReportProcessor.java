package sales;


import com.fasterxml.jackson.databind.ObjectMapper;


import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;


public class ReportProcessor {

    public static final ObjectMapper mapper = createMapper();

    private static ObjectMapper createMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        mapper.enable(SerializationFeature.INDENT_OUTPUT);
        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        return mapper;
    }

    public static void exportJson(Report report, Path file) throws IOException {
        mapper.writeValue(file.toFile(), report);
    }

    public static void exportCsv(List<CategorySummary> summaries, Path file) throws IOException {
        String header = "category,itemCount,revenue,averagePrice\n";
        String lines = summaries.stream().map(
                summary -> {
                    return String.format("%s,%s,%s,%s",
                            summary.category(),
                            summary.itemCount(),
                            summary.revenue(),
                            summary.averagePrice()
                    );
                }
        ).collect(Collectors.joining("\n"));
        String csv = header + lines;
        Files.writeString(file, csv);
    }

    public static Report loadReport(Path file) throws IOException {
        return mapper.readValue(file.toFile(), Report.class);
    }


    public static BigDecimal totalRevenue(List<Sale> sales) {

        return sales.stream()
                .map(Sale::revenue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

    }

    public static List<Sale> topByRevenue(List<Sale> sales, int limit) {
        if (limit < 0) {
            throw new IllegalArgumentException("Invalid limit");
        }
        return sales.stream()
                .sorted(Comparator.comparing(Sale::revenue).reversed())
                .limit(limit)
                .toList();
    }

    public static Map<String, BigDecimal> revenueByCategory(List<Sale> sales) {
        return sales.stream()
                .collect(Collectors.groupingBy(
                        Sale::category,
                        LinkedHashMap::new,
                        Collectors.reducing(
                                BigDecimal.ZERO,
                                Sale::revenue,
                                BigDecimal::add)
                ))
                .entrySet().stream()
                .sorted(Map.Entry.<String, BigDecimal>comparingByValue().reversed())
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (existing, replacement) -> existing,
                        LinkedHashMap::new

                ));
    }

    public static Map<String, BigDecimal> averagePriceByCategory(List<Sale> sales) {
        return sales.stream()
                .collect(Collectors.groupingBy(
                        Sale::category,
                        Collectors.teeing(
                                Collectors.reducing(
                                        BigDecimal.ZERO,
                                        Sale::unitPrice,
                                        BigDecimal::add
                                ),
                                Collectors.counting(),
                                (sum, count) -> sum.divide(BigDecimal.valueOf(count), 2, RoundingMode.HALF_UP)
                        )
                ));
    }

    public static Optional<LocalDate> bestSellingDay(List<Sale> sales) {
        return sales.stream()
                .collect(Collectors.groupingBy(
                        Sale::date,
                        Collectors.reducing(
                                BigDecimal.ZERO,
                                Sale::revenue,
                                BigDecimal::add)

                ))
                .entrySet().stream()
                .max(Map.Entry.<LocalDate, BigDecimal>comparingByValue())

                .map(Map.Entry::getKey);

    }

    public static List<CategorySummary> categorySummaries(List<Sale> sales) {
        return sales.stream()
                .collect(Collectors.groupingBy(
                                Sale::category,
                                Collectors.collectingAndThen(
                                        Collectors.<Sale>toList(),
                                        list ->
                                        {
                                            BigDecimal total = totalRevenue(list);
                                            String category = list.get(0).category();
                                            long itemCount = 0;
                                            for (Sale sale : list) {
                                                itemCount += sale.quantity();
                                            }
                                            BigDecimal avgPrice = total.divide(BigDecimal.valueOf(itemCount),
                                                    2,
                                                    RoundingMode.HALF_UP);
                                            return new CategorySummary(category, itemCount, total, avgPrice);
                                        }

                                )
                        )
                ).values().stream()
                .sorted(Comparator.comparing(CategorySummary::revenue).reversed())
                .toList();
    }


}

