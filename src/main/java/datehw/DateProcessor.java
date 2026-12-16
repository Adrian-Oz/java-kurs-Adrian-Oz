package datehw;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjuster;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.stream.Collectors;

public class DateProcessor {


    public static int age(LocalDate birthDate, Clock clock) {
        LocalDate today = LocalDate.now(clock);

        return Period.between(birthDate, today).getYears();
    }

    public static LocalDate nextPayday(LocalDate from) {
        LocalDate lastDay = YearMonth.from(from).atEndOfMonth();

        if (lastDay.getDayOfWeek() == DayOfWeek.SATURDAY) {
            return lastDay.minusDays(1);
        }

        if (lastDay.getDayOfWeek() == DayOfWeek.SUNDAY) {
            return lastDay.minusDays(2);
        }

        return lastDay;
    }

    public static long businessDaysBetween(LocalDate from, LocalDate to) {
        return from.datesUntil(to.plusDays(1))
                .filter(date -> {
                    DayOfWeek day = date.getDayOfWeek();
                    return day != DayOfWeek.SATURDAY
                            && day != DayOfWeek.SUNDAY;
                })
                .count();
    }

    public static ZonedDateTime convertTimezone(ZonedDateTime dt, String targetZone) {
        return dt.withZoneSameInstant(ZoneId.of(targetZone));
    }

    public static String formatForLocale(LocalDateTime dt, String languageTag) {
        DateTimeFormatter formatter = DateTimeFormatter
                .ofPattern("d MMMM yyyy", Locale.forLanguageTag(languageTag));

        return dt.format(formatter);
    }

    public static List<LocalDate> fridays13(int year) {
        List<LocalDate> result = new ArrayList<>();

        for (int month = 1; month <= 12; month++) {
            LocalDate date = LocalDate.of(year, month, 13);

            if (date.getDayOfWeek() == DayOfWeek.FRIDAY) {
                result.add(date);
            }
        }

        return result;
    }

    // could change it to enumMap so it would be in order ?
    public static Map<Month, Long> businessDaysPerMonth(int year) {
        return Year.of(year)
                .atDay(1)
                .datesUntil(Year.of(year + 1).atDay(1))
                .filter(date -> {
                    DayOfWeek day = date.getDayOfWeek();
                    return day != DayOfWeek.SATURDAY && day != DayOfWeek.SUNDAY;
                }).collect(Collectors.groupingBy(
                        LocalDate::getMonth,
                        () -> new EnumMap<>(Month.class),
                        Collectors.counting()
                ));
    }

    public static LocalDate nthWeekdayOfMonth(YearMonth month, DayOfWeek day, int n) {
       LocalDate result = month.atDay(1).with(TemporalAdjusters.dayOfWeekInMonth(n, day));

       if(!YearMonth.from(result).equals(month)) {
           throw  new IllegalArgumentException("Weekday is outside of the Month");
       }
       return result;
    }

    public static String howLong(LocalDateTime from, LocalDateTime to) {
        Period period = Period.between(from.toLocalDate(), to.toLocalDate());

        LocalDateTime rest = from.plus(period);

        Duration duration = Duration.between(rest, to);

        long hours = duration.toHours();
        long minutes = duration.toMinutesPart();

        return String.format("%d lat %d miesięcy %d dni, %d godzin %d minut",
                period.getYears(),
                period.getMonths(),
                period.getDays(),
                hours,
                minutes
        );
    }

}
