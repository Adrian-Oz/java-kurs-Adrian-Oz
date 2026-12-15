package sales;


import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.util.List;

public class Main {
    public static void main(String[] args) throws IOException {

        Path path = Path.of("sales.csv");
        List<Sale> sales = List.of(
                new Sale(LocalDate.of(2026, 11, 25), 101, "Laptop", "ELECTRONICS", 2, new BigDecimal("3499.99")),
                new Sale(LocalDate.of(2026, 11, 25), 102, "Mouse", "ELECTRONICS", 5, new BigDecimal("79.99")),
                new Sale(LocalDate.of(2026, 11, 25), 103, "Keyboard", "ELECTRONICS", 3, new BigDecimal("149.50")),
                new Sale(LocalDate.of(2026, 11, 25), 104, "Monitor", "ELECTRONICS", 1, new BigDecimal("899.00")),
                new Sale(LocalDate.of(2026, 11, 25), 105, "USB Cable", "ELECTRONICS", 10, new BigDecimal("19.99")),
                new Sale(LocalDate.of(2026, 11, 25), 201, "Bread", "FOOD", 20, new BigDecimal("4.50")),
                new Sale(LocalDate.of(2026, 11, 25), 202, "Milk", "FOOD", 15, new BigDecimal("3.99")),
                new Sale(LocalDate.of(2026, 11, 25), 203, "Cheese", "FOOD", 8, new BigDecimal("12.50")),
                new Sale(LocalDate.of(2026, 11, 25), 204, "Apples", "FOOD", 12, new BigDecimal("5.99")),
                new Sale(LocalDate.of(2026, 11, 25), 205, "Coffee", "FOOD", 6, new BigDecimal("24.99")),

                new Sale(LocalDate.of(2026, 11, 26), 301, "T-Shirt", "CLOTHING", 4, new BigDecimal("49.99")),
                new Sale(LocalDate.of(2026, 11, 26), 302, "Jeans", "CLOTHING", 2, new BigDecimal("129.99")),
                new Sale(LocalDate.of(2026, 11, 26), 303, "Jacket", "CLOTHING", 1, new BigDecimal("249.00")),
                new Sale(LocalDate.of(2026, 11, 26), 304, "Socks", "CLOTHING", 10, new BigDecimal("9.99")),
                new Sale(LocalDate.of(2026, 11, 26), 305, "Hoodie", "CLOTHING", 3, new BigDecimal("89.99")),
                new Sale(LocalDate.of(2026, 11, 26), 401, "Desk", "FURNITURE", 1, new BigDecimal("599.00")),
                new Sale(LocalDate.of(2026, 11, 26), 402, "Chair", "FURNITURE", 2, new BigDecimal("349.99")),
                new Sale(LocalDate.of(2026, 11, 26), 403, "Bookshelf", "FURNITURE", 1, new BigDecimal("459.00")),
                new Sale(LocalDate.of(2026, 11, 26), 404, "Lamp", "FURNITURE", 5, new BigDecimal("79.99")),
                new Sale(LocalDate.of(2026, 11, 26), 405, "Table", "FURNITURE", 1, new BigDecimal("799.00")),

                new Sale(LocalDate.of(2026, 11, 27), 501, "Shampoo", "COSMETICS", 7, new BigDecimal("19.99")),
                new Sale(LocalDate.of(2026, 11, 27), 502, "Soap", "COSMETICS", 12, new BigDecimal("5.99")),
                new Sale(LocalDate.of(2026, 11, 27), 503, "Toothpaste", "COSMETICS", 9, new BigDecimal("8.50")),
                new Sale(LocalDate.of(2026, 11, 27), 504, "Perfume", "COSMETICS", 2, new BigDecimal("159.99")),
                new Sale(LocalDate.of(2026, 11, 27), 505, "Deodorant", "COSMETICS", 6, new BigDecimal("14.99")),
                new Sale(LocalDate.of(2026, 11, 27), 106, "Webcam", "ELECTRONICS", 2, new BigDecimal("199.00")),
                new Sale(LocalDate.of(2026, 11, 27), 206, "Orange Juice", "FOOD", 10, new BigDecimal("6.99")),
                new Sale(LocalDate.of(2026, 11, 27), 306, "Cap", "CLOTHING", 4, new BigDecimal("29.99")),
                new Sale(LocalDate.of(2026, 11, 27), 406, "Nightstand", "FURNITURE", 2, new BigDecimal("189.00")),
                new Sale(LocalDate.of(2026, 11, 27), 506, "Face Cream", "COSMETICS", 3, new BigDecimal("39.99"))
        );
        List<String> invalid = List.of(
                "2026-11-25,601,Headphones,ELECTRONICS,5",
                "2026-11-25,602,Speaker,ELECTRONICS,many,199.99",
                "2026-99-45,603,Microphone,ELECTRONICS,2,99.99",
                ""
        );

        try (BufferedWriter writer = Files.newBufferedWriter(path, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
            writer.write("date,product_id,product_name,category,quantity,unit_price");
            writer.newLine();
            for (Sale sale : sales) {
                String line = String.format(
                        "%s,%d,%s,%s,%d,%s",
                        sale.date(),
                        sale.productId(),
                        sale.productName(),
                        sale.category(),
                        sale.quantity(),
                        sale.unitPrice()
                );
                writer.write(line);
                writer.newLine();
            }
            writer.newLine();


            for (String line : invalid) {
                writer.write(line);
                writer.newLine();
            }


        }
        List<Sale> saleList = SalesLoader.load(path);
//        System.out.println(SalesLoader.getSkippedCount());
//        System.out.println(SalesLoader.getLoadedCount());
        System.out.println("Total revenue: " + ReportProcessor.totalRevenue(saleList));
        System.out.println("TOP 3: " + ReportProcessor.topByRevenue(sales, 3));
        System.out.println("Revenue by category: " + ReportProcessor.revenueByCategory(saleList));
        System.out.println("AVG unit price by category: " + ReportProcessor.averagePriceByCategory(saleList));
        System.out.println("CategorySummary " + ReportProcessor.categorySummaries(saleList));

        Report rep1 = new Report(
                LocalDate.now(),
                SalesLoader.getLoadedCount(),
                SalesLoader.getSkippedCount(),
                ReportProcessor.totalRevenue(saleList),
                ReportProcessor.topByRevenue(saleList, 3),
                ReportProcessor.categorySummaries(saleList)
        );
        Path outputJson = Path.of("reportJson.json");
        Path outputCsv = Path.of("reportCsv.csv");
        ReportProcessor.exportJson(rep1, outputJson);
        ReportProcessor.exportCsv(ReportProcessor.categorySummaries(saleList), outputCsv);
        Report loadedReport = ReportProcessor.loadReport(outputJson);
        System.out.println(loadedReport);
        System.out.println(rep1.totalRevenue().equals(loadedReport.totalRevenue()));

        Path apiResponse = Path.of("api-response.json");
        System.out.println(SalesLoader.readFromApiResponse(apiResponse));
    }


}
