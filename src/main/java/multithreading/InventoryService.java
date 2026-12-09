package multithreading;

import java.util.concurrent.ThreadLocalRandom;

public class InventoryService {
    public boolean reserve(Order o) throws InterruptedException {
        int delay = ThreadLocalRandom.current().nextInt(100, 501);
        int chance = ThreadLocalRandom.current().nextInt(1, 6);

        Thread.sleep(delay);

        if (chance == 5) {
            throw new RuntimeException("Reservation failed");
        }
        return true;
    }
}
