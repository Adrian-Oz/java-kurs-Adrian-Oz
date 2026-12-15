package multithreading;

import java.util.concurrent.ThreadLocalRandom;

public class EmailService {
    public void sendConfirmation(Order o) throws InterruptedException {
        int delay = ThreadLocalRandom.current().nextInt(100, 501);
        int chance = ThreadLocalRandom.current().nextInt(1, 6);

        Thread.sleep(delay);

        if (chance == 5) {
            throw new RuntimeException("Email delivery failed");
        }

        System.out.println("Confirmation email sent for order: " + o);
    }
}
