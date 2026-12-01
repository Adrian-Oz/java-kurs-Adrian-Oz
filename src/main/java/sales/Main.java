package sales;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {


        Product p1 = new Product("E-1", "Laptop", "ELECTRONICS", new BigDecimal("4200"), 5, 4.4d);
        Product p2 = new Product("E-2", "CPU", "ELECTRONICS", new BigDecimal("1200"), 10, 4d);
        Product p3 = new Product("E-3", "GPU", "ELECTRONICS", new BigDecimal("6700"), 0, 3.5d);
        Product p4 = new Product("E-4", "RAM", "ELECTRONICS", new BigDecimal("1400"), 20, 2.5d);
        Product p5 = new Product("E-5", "Motherboard", "ELECTRONICS", new BigDecimal("420"), 100, 5d);
        Product p6 = new Product("F-1", "Apple", "FOOD", new BigDecimal("2.4"), 100, 4.5d);
        Product p7 = new Product("F-2", "Banana", "FOOD", new BigDecimal("1.2"), 100, 1d);

        ProductCatalog.addProduct(p1);
        ProductCatalog.addProduct(p2);
        ProductCatalog.addProduct(p3);
        ProductCatalog.addProduct(p4);
        ProductCatalog.addProduct(p5);
        ProductCatalog.addProduct(p6);
        ProductCatalog.addProduct(p7);

        System.out.println(ProductCatalog.categoryList());
        System.out.println(ProductCatalog.countByCategory());
        System.out.println(ProductCatalog.averageRatingByCategory());
        System.out.println(ProductCatalog.productNamesByCategory());
        System.out.println(ProductCatalog.mostExpensiveByCategory());
        System.out.println(ProductCatalog.splitByAvailability());
        System.out.println(ProductCatalog.stockValueByCategory());

        OrderLine oL1 = new OrderLine(p1, 2);
        OrderLine oL2 = new OrderLine(p2, 1);
        OrderLine oL3 = new OrderLine(p7, 10);
        OrderLine oL4 = new OrderLine(p6, 5);

        LocalDate currentDate = LocalDate.now();
        Order order1 = new Order("1", "Adrian", currentDate, List.of(oL1, oL2));
        Order order2 = new Order("2", "Klaudia", currentDate, List.of(oL4, oL3));

        Orders.addOrder(order1);
        Orders.addOrder(order2);

        System.out.println(Orders.orderTotal(order1));
        System.out.println(Orders.revenueByCustomer());
        System.out.println(Orders.unitsSoldByProduct());
        System.out.println(Orders.top3BestSelling());
        System.out.println(Orders.largestOrder());

        System.out.println(ProductCatalog.textReport());

    }


}
