package sales;

import order.Catalog;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

public class ProductCatalog {
    private static final List<Product> CATALOG = new ArrayList<>();

    public static void addProduct(Product p) {
        CATALOG.add(p);
    }

    public static List<Product> availableSorted() {
        return CATALOG.stream()
                .filter(p -> p.stock() > 0)
                .sorted(Comparator.comparing(Product::price))
                .toList();
    }

    public static List<String> namesInCategory(String category) {
        return CATALOG.stream()
                .filter(p -> p.category().equals(category))
                .sorted(Comparator.comparing(Product::name))
                .map(Product::name)
                .toList();
    }

    public static Optional<Product> mostExpensive() {
        return CATALOG.stream()
                .max(Comparator.comparing(Product::price));
    }

    public static Optional<Product> bestRatedInCategory(String category) {
        return CATALOG.stream()
                .filter(product -> product.category().equals(category))
                .max(Comparator.comparing(Product::rating));
    }

    public static List<Product> page(int pageNumber, int pageSize) {
        return CATALOG.stream()
                .sorted(Comparator.comparing(Product::name))
                .skip((long) pageNumber * pageSize)
                .limit(pageSize)
                .toList();
    }

    public static boolean allRated() {
        return CATALOG.stream()
                .allMatch(product -> product.rating() > 0);
    }

    public static boolean hasOutOfStock() {
        return CATALOG.stream()
                .anyMatch(product -> product.stock() == 0);
    }

    public static String categoryList() {
        return CATALOG.stream()
                .map(Product::category)
                .distinct()
                .collect(Collectors.joining(", ", "[", "]"));
    }

    public static Map<String, List<Product>> byCategory() {
        return CATALOG.stream()
                .collect(Collectors.groupingBy(Product::category));
    }

    public static Map<String, Long> countByCategory() {
        return CATALOG.stream()
                .collect(Collectors.groupingBy(Product::category, Collectors.counting()));
    }

    public static Map<String, Double> averageRatingByCategory() {
        return CATALOG.stream().collect(
                Collectors.groupingBy(Product::category,
                        Collectors.averagingDouble(Product::rating))
        );
    }

    public static Map<String, List<String>> productNamesByCategory() {
        return CATALOG.stream()
                .collect(Collectors.groupingBy(Product::category,
                        Collectors.mapping(Product::name,
                                Collectors.toList())));
    }

    public static Map<String, Optional<Product>> mostExpensiveByCategory() {
        return CATALOG.stream()
                .collect(Collectors.groupingBy(Product::category,
                        Collectors.maxBy(Comparator.comparing(Product::price))));
    }

    public static Map<Boolean, List<Product>> splitByAvailability() {
        return CATALOG.stream()
                .collect(Collectors.partitioningBy(p -> p.stock() > 0));
    }

    public static TreeMap<String, BigDecimal> stockValueByCategory() {
        return CATALOG.stream()
                .collect(Collectors.groupingBy(
                        Product::category,
                        TreeMap::new,
                        Collectors.reducing(BigDecimal.ZERO, p -> p.price().multiply(new BigDecimal(p.stock())), BigDecimal::add))
                );
    }

    public static IntSummaryStatistics stockStatistics() {
        return CATALOG.stream()
                .collect(Collectors.summarizingInt(Product::stock));
    }

    public static Map<String, DoubleSummaryStatistics> priceStatsByCategory() {
        return CATALOG.stream()
                .collect(Collectors.groupingBy(Product::category,
                        Collectors.summarizingDouble(p -> p.price().doubleValue())));
    }

    public static String textReport() {
        return CATALOG.stream()
                .collect(Collectors.groupingBy(Product::category))
                .entrySet().stream()
                .map(entry -> String.format(
                        "%s: %d produktów, średnia ocena %.1f, najdroższy: %s",
                        entry.getKey(),
                        entry.getValue().size(),
                        entry.getValue().stream().collect(Collectors.averagingDouble(Product::rating)),
                        entry.getValue().stream()
                                .max(Comparator.comparing(Product::price))
                                .orElseThrow()
                                .name()
                ))
                .collect(Collectors.joining("\n"));
    }

}
