package datehw;

import java.time.*;
import java.util.Date;

public class Main {

    public static void main(String[] args) {
        Clock clock = Clock.fixed(
                Instant.parse("2026-12-14T12:00:00Z"),
                ZoneOffset.UTC
        );
        LocalDate birthDate = LocalDate.of(1997, 12, 20);

        System.out.println(DateProcessor.age(birthDate, clock));

        long result = DateProcessor.businessDaysBetween(
                LocalDate.of(2026, 12, 14),
                LocalDate.of(2026, 12, 20)
        );

        System.out.println(result);


        ZonedDateTime warsaw = ZonedDateTime.of(
                2026, 12, 14,
                12, 0, 0, 0,
                ZoneId.of("Europe/Warsaw")
        );

        ZonedDateTime tokyo = DateProcessor.convertTimezone(warsaw, "Asia/Tokyo");

        System.out.println(warsaw);
        System.out.println(tokyo);

        System.out.println(DateProcessor.fridays13(2026));

        System.out.println(DateProcessor.businessDaysPerMonth(2026));

        System.out.println(DateProcessor.nthWeekdayOfMonth(YearMonth.of(2026, 11), DayOfWeek.THURSDAY, 3));

        LocalDateTime from = LocalDateTime.of(1997, 12, 20, 0, 0);
        LocalDateTime to = LocalDateTime.of(2026, 12, 14, 0, 0);

        System.out.println(DateProcessor.howLong(from, to));
    }


}
