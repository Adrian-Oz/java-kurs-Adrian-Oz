package sales;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

public class Orders {
    private static final Map<String, Order> ORDERS = new HashMap();

    public static void addOrder(Order order) {
        ORDERS.put(order.id(), order);
    }

    public static List<Product> allOrderedProducts() {
        return ORDERS.values().stream().
                flatMap(order -> order.lines().stream())
                .map(OrderLine::product)
                .distinct()
                .toList();
    }

    public static BigDecimal orderTotal(Order order) {
        return order.lines().stream()
                .map(orderLine -> orderLine.product().price().multiply(new BigDecimal(orderLine.quantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public static Map<String, BigDecimal> revenueByCustomer() {
        return ORDERS.values().stream()
                .collect(Collectors.groupingBy(
                        Order::customer,
                        Collectors.reducing(
                                BigDecimal.ZERO,
                                order -> order.lines().stream().map(
                                                line -> line.product().price()
                                                        .multiply(BigDecimal.valueOf(line.quantity())))
                                        .reduce(BigDecimal.ZERO, BigDecimal::add),
                                BigDecimal::add
                        )
                ));


    }

    public static Map<String, Integer> unitsSoldByProduct() {
        return ORDERS.values().stream()
                .flatMap(order -> order.lines().stream())
                .collect(Collectors.groupingBy(
                        orderLine -> orderLine.product().sku(),
                        Collectors.summingInt(OrderLine::quantity)
                ));

    }

    public static List<Product> top3BestSelling() {
        return ORDERS.values().stream()
                .flatMap(order -> order.lines().stream())
                .collect(Collectors.groupingBy(
                        OrderLine::product,
                        Collectors.summingInt(OrderLine::quantity)
                )).entrySet().stream()
                .sorted(Map.Entry.<Product, Integer>comparingByValue().reversed())
                .limit(3)
                .map(Map.Entry::getKey).toList();
    }

    public static Optional<Order> largestOrder() {
        return ORDERS.values().stream()
                .max(Comparator.comparing(Orders::orderTotal));
    }

}
