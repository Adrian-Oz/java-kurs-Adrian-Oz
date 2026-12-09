package multithreading;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;


// AtomicInteger is not enough, because normal map putIfAbsent isn't atomic.

public class Main {
    public static void main(String[] args) throws ExecutionException, InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(10);
        BookingSystem bookingSystem = new BookingSystem();
        PaymentService paymentService = new PaymentService();

        Callable<Integer> task = () -> {
            int succesfull = 0;
            String customer = Thread.currentThread().getName();
            for (int seat = 5; seat < 10; seat++) {
                if (bookingSystem.reserve(seat, customer)) {
                    succesfull++;
                }
            }
            return succesfull;
        };

        List<Future<Integer>> futureResults = new ArrayList<>();

        for (int i = 0; i < 10; i++) {
            Future<Integer> future = executor.submit(task);
            futureResults.add(future);
        }
        executor.shutdown();
        int totalSuccessful = 0;
        for (Future<Integer> result : futureResults) {
            totalSuccessful += result.get();
        }

        System.out.println(totalSuccessful);
        System.out.println(bookingSystem.availableCount());
        System.out.println(bookingSystem.reservations());


        Thread t1 = new Thread(() ->
                System.out.println(bookingSystem.reserveAdjacent(10, 5))
        );

        Thread t2 = new Thread(() ->
                System.out.println(bookingSystem.reserveAdjacent(12, 5))
        );

        t1.start();
        t2.start();


        try {
            t1.join();
            t2.join();
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }


        System.out.println(bookingSystem.reservations());
        System.out.println(bookingSystem.availableCount());


        List<Order> orders = List.of(
                new Order("ORD-001", "John", new BigDecimal("150.00")),
                new Order("ORD-002", "Alice", new BigDecimal("250.00")),
                new Order("ORD-003", "Mark", new BigDecimal("75.00"))
        );

        OrderProcessor processor = new OrderProcessor(5);

        List<CompletableFuture<OrderResult>> futures = orders.stream()
                .map(processor::processAsync)
                .toList();

        for (CompletableFuture<OrderResult> future : futures) {
            System.out.println(future.join());
        }

        Order order = new Order("ORD-001", "John", new BigDecimal("150.00"));
        Order END = new Order("END", "END", BigDecimal.ZERO);
        System.out.println(processor.buildSummary(order).join());

//        CZĘŚĆ 4 - kolejka i liczniki
        AtomicInteger processed = new AtomicInteger(0);
        AtomicInteger rejected = new AtomicInteger(0);
        Queue<CompletableFuture<Void>> queueFutures = new ConcurrentLinkedQueue<>();
        ConcurrentHashMap<String, Integer> ordersPerCustomer = new ConcurrentHashMap<>();
        Thread producer = new Thread(() -> {
            try {
                for (int i = 0; i < 30; i++) {
                    OrderQueue.QUEQUE.put(order);
                }
                for (int i = 0; i < 3; i++) {
                    OrderQueue.QUEQUE.put(END);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }

        });


        Runnable consume = () -> {
            while (true) {
                Order consumeOrder = null;
                try {
                    consumeOrder = OrderQueue.QUEQUE.take();
                    System.out.println(consumeOrder + Thread.currentThread().getName());
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
                if (consumeOrder.id().equals("END")) {
                    break;
                }
                queueFutures.add(processor.processAsync(consumeOrder)
                        .thenAccept(result -> {
                            if (result.success()) {
                                processed.incrementAndGet();
                            } else {
                                rejected.incrementAndGet();
                            }
                        }));
                ordersPerCustomer.merge(
                        consumeOrder.customer(),
                        1,
                        Integer::sum
                );
            }
        };


        Thread consumer1 = new Thread(consume);
        Thread consumer2 = new Thread(consume);
        Thread consumer3 = new Thread(consume);

        producer.start();
        consumer1.start();
        consumer2.start();
        consumer3.start();

        try {
            producer.join();
            consumer1.join();
            consumer2.join();
            consumer3.join();
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        CompletableFuture.allOf(
                queueFutures.toArray(CompletableFuture[]::new)
        ).join();
        System.out.println(processed);
        System.out.println(rejected);
        int total = ordersPerCustomer.values().stream()
                .mapToInt(Integer::intValue)
                .sum();

        System.out.println("Total orders: " + total);

        processor.shutdown();
    }

}
