package multithreading;

import java.util.Map;
import java.util.concurrent.*;

public class BookingSystem {
    private static final int TOTAL_SEATS = 20;
    private final Map<Integer, String> reservations = new ConcurrentHashMap<>();

    public synchronized boolean reserve(int seatNumber, String customer) {
        if (seatNumber < 1 || seatNumber > TOTAL_SEATS) {
            return false;
        }
        return reservations.putIfAbsent(seatNumber, customer) == null;
    }

    public int availableCount() {
        return TOTAL_SEATS - reservations.size();
    }

    public Map<Integer, String> reservations() {
        return Map.copyOf(reservations);
    }

    public synchronized boolean reserveAdjacent(int first, int count) {
        if (first < 1 || count < 1 || first + count - 1 > TOTAL_SEATS) {
            return false;
        }

        for (int seat = first; seat < first + count; seat++) {
            if (reservations.containsKey(seat)) {
                return false;
            }
        }

        for (int seat = first; seat < first + count; seat++) {
            reserve(seat, Thread.currentThread().getName());
        }
        return true;
    }


}
