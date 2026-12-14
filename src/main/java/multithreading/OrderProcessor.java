package multithreading;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;


public class OrderProcessor {
    OrderProcessor(int threads) {
        executorService = Executors.newFixedThreadPool(threads);
    }

    private final ExecutorService executorService;
    private final PaymentService paymentService = new PaymentService();
    private final InventoryService inventoryService = new InventoryService();
    private final EmailService emailService = new EmailService();

    public OrderResult processOrder(Order order) {
        try {
            boolean paymentSuccess = paymentService.charge(order);

            if (!paymentSuccess) {
                return new OrderResult(order.id(), false, "Payment failed");
            }

            boolean inventorySuccess = inventoryService.reserve(order);

            if (!inventorySuccess) {
                return new OrderResult(order.id(), false, "Inventory reservation failed");
            }

            emailService.sendConfirmation(order);

            return new OrderResult(order.id(), true, "Order processed successfully");
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

    }


    public List<OrderResult> processAll(List<Order> orders) throws InterruptedException, ExecutionException {
        List<Callable<OrderResult>> tasks = orders.stream()
                .<Callable<OrderResult>>map(order -> () -> processOrder(order))
                .toList();

        List<Future<OrderResult>> futures = executorService.invokeAll(tasks);
        List<OrderResult> results = new ArrayList<>();
        for (Future<OrderResult> future : futures) {
            results.add(future.get());
        }
        return results;
    }

    public void shutdown() {
        executorService.shutdown();

        try {
            if (!executorService.awaitTermination(5, TimeUnit.SECONDS)) {
                executorService.shutdownNow();
            }
        } catch (InterruptedException e) {
            executorService.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }


    public CompletableFuture<OrderResult> processAsync(Order order) {
        return CompletableFuture.supplyAsync(
                        () -> {
                            try {
                                return paymentService.charge(order);
                            } catch (InterruptedException e) {
                                throw new RuntimeException(e);
                            }
                        }, executorService)
                .thenCompose(paymentSuccess -> {
                    if (!paymentSuccess) {
                        throw new RuntimeException("Payment failed");
                    }
                    return CompletableFuture.supplyAsync(
                            () -> {
                                try {
                                    return inventoryService.reserve(order);
                                } catch (InterruptedException e) {
                                    throw new RuntimeException(e);
                                }
                            }, executorService);
                })
                .thenCompose(inventorySuccess -> {
                    if (!inventorySuccess) {
                        throw new RuntimeException("Inventory reservation failed");
                    }
                    return CompletableFuture.runAsync(
                            () -> {
                                try {
                                    emailService.sendConfirmation(order);
                                } catch (InterruptedException e) {
                                    throw new RuntimeException(e);
                                }
                            }, executorService
                    );
                }).thenApply(unused ->
                        new OrderResult(order.id(), true, "Order processed successfully"))
                .exceptionally(exception ->
                        new OrderResult(order.id(), false, exception.getMessage())
                );

    }

    public CompletableFuture<String> buildSummary(Order order) {
        CompletableFuture<String> customer = CompletableFuture.supplyAsync(
                () -> "Customer: " + order.customer(), executorService
        );
        CompletableFuture<String> history = CompletableFuture.supplyAsync(
                () -> "Order history: ....", executorService
        );
        CompletableFuture<String> inventory = CompletableFuture.supplyAsync(
                () -> "Inventory: ....", executorService
        );

        return customer.thenCombine(history, (c, h) -> c + "\n" + h)
                .thenCombine(inventory, (summary, i) -> summary + "\n" + i);
    }

    public List<OrderResult> processAllAsync(List<Order> orders) {
        List<CompletableFuture<OrderResult>> futures = orders.stream()
                .map(this::processAsync).toList();

        CompletableFuture.allOf(
                futures.toArray(new CompletableFuture[0])
        ).join();

        return futures.stream()
                .map(CompletableFuture::join)
                .toList();
    }


}
//13
//Using default thread pool on blocking operations causes reduction of availability of threads.
