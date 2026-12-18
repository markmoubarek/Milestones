package com.mark.milestones;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.MonthDay;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** All milestones counted from May 28, 2016 (day 0). Pure java.time, no Android code, so it can be tested anywhere. */
public final class Milestones {
    public static final LocalDate START = LocalDate.of(2016, 5, 28);
    /** Hours, minutes and seconds milestones count from midnight Pacific time on the start date. */
    public static final ZonedDateTime START_TIME = START.atStartOfDay(ZoneId.of("America/Los_Angeles"));

    public static final class Milestone {
        public final String label, note;
        public final LocalDate date;
        /** The exact moment it happens: midnight local time, or the exact second for time-based ones. */
        public final Instant instant;

        Milestone(String label, String note, LocalDate date, Instant instant) {
            this.label = label; this.note = note; this.date = date; this.instant = instant;
        }
    }

    private Milestones() {}

    static String n(long v) { return String.format(Locale.US, "%,d", v); }

    private static final Map<MonthDay, String> FIXED = new HashMap<>();
    static {
        FIXED.put(MonthDay.of(1, 1), "New Year's Day");
        FIXED.put(MonthDay.of(1, 7), "On Jan 7");
        FIXED.put(MonthDay.of(1, 10), "On Jan 10");
        FIXED.put(MonthDay.of(2, 14), "Valentine's Day");
        FIXED.put(MonthDay.of(3, 14), "Pi Day");
        FIXED.put(MonthDay.of(3, 26), "On Mar 26");
        FIXED.put(MonthDay.of(5, 28), "Anniversary");
        FIXED.put(MonthDay.of(6, 19), "Juneteenth");
        FIXED.put(MonthDay.of(6, 28), "Tau Day");
        FIXED.put(MonthDay.of(7, 4), "July 4th");
        FIXED.put(MonthDay.of(10, 31), "Halloween");
        FIXED.put(MonthDay.of(11, 11), "Veterans Day");
        FIXED.put(MonthDay.of(12, 24), "Christmas Eve");
        FIXED.put(MonthDay.of(12, 25), "Christmas");
        FIXED.put(MonthDay.of(12, 31), "New Year's Eve");
    }

    /** A note for an auto-generated milestone: a holiday or one of Mark's dates if it lands on one. */
    static String noteFor(LocalDate d, String fallback) {
        String fixed = FIXED.get(MonthDay.from(d));
        if (fixed != null) return fixed;
        int y = d.getYear();
        if (d.equals(LocalDate.of(y, 11, 1).with(TemporalAdjusters.dayOfWeekInMonth(4, DayOfWeek.THURSDAY)))) return "Thanksgiving";
        if (d.equals(LocalDate.of(y, 5, 1).with(TemporalAdjusters.lastInMonth(DayOfWeek.MONDAY)))) return "Memorial Day";
        if (d.equals(LocalDate.of(y, 9, 1).with(TemporalAdjusters.firstInMonth(DayOfWeek.MONDAY)))) return "Labor Day";
        if (d.getDayOfMonth() == 1) return "1st of the month";
        if (d.getMonthValue() == d.getDayOfMonth()) return "On " + d.getMonthValue() + "/" + d.getDayOfMonth();
        return fallback;
    }

    public static List<Milestone> all(ZoneId zone) {
        Map<String, Milestone> map = new LinkedHashMap<>();
        // Hand-picked ones from the chat come first, so their notes win.
        for (Milestone m : curated(zone)) map.putIfAbsent(m.label, fix(m, zone));
        // Generated: every 100 days, every 50 weeks, every anniversary, and repeating digits.
        for (long d = 100; d <= 15000; d += 100) put(map, days(d, null), zone);
        for (long w = 50; w <= 2200; w += 50) put(map, weeks(w, null), zone);
        for (long d : new long[]{1111, 2222, 3333, 4444, 5555, 6666, 7777, 8888, 9999, 11111}) put(map, days(d, "All the same digits"), zone);
        for (long w : new long[]{111, 222, 333, 444, 555, 666, 777, 888, 999, 1111, 2222}) put(map, weeks(w, "All the same digits"), zone);
        for (int y = 1; y <= 41; y++) {
            LocalDate d = START.plusYears(y);
            String label = y + (y == 1 ? " year" : " years");
            map.putIfAbsent(label, at(label, "Anniversary", d, zone));
        }
        List<Milestone> list = new ArrayList<>(map.values());
        list.sort(Comparator.comparing((Milestone m) -> m.instant).thenComparing(m -> m.label));
        return list;
    }

    /** Milestones that have not happened yet, at this moment. */
    public static List<Milestone> upcoming(Instant now, ZoneId zone) {
        List<Milestone> out = new ArrayList<>();
        for (Milestone m : all(zone)) if (!m.date.isBefore(now.atZone(zone).toLocalDate())) out.add(m);
        return out;
    }

    /** The last milestone already passed, or the start date. Used for the progress bar. */
    public static LocalDate previousDate(Instant now, ZoneId zone) {
        LocalDate today = now.atZone(zone).toLocalDate(), prev = START;
        for (Milestone m : all(zone)) if (m.date.isBefore(today)) prev = m.date;
        return prev;
    }

    // ---- builders ----
    private static Milestone[] curated(ZoneId z) {
        return new Milestone[]{
            planet(3870.64, "44 Mercury years", "New Year's Day", z), days(4000, "Next big one"), days(4096, "2 to the 12th, and 64 squared"),
            months(131, "Palindrome"), weeks(570, "1st of the month"), planet(4121.88, "6 Mars years", "Mars", z), days(4181, "Fibonacci"),
            secs(360_000_000L, "100,000 hours", "Also 6,000,000 minutes", z), weeks(600, "Thanksgiving weekend"), planet(4332.59, "1 Jupiter year", "One lap", z),
            days(4444, "All fours"), weeks(650, "Veterans Day, 11/11"), months(150, "Round"), days(4600, "New Year's Eve"),
            secs(400_000_000L, "400,000,000 seconds", "About 111,111 hours", z), weeks(666, "On 3/3"), days(4975, "On Jan 10"), days(5000, "Round"),
            days(5050, "On Mar 26"), days(5225, "Constitution Day"), weeks(750, "On Oct 12"), days(5300, "1st of the month"), days(5432, "Gagarin Day, sequence 5-4-3-2"),
            days(5500, "Juneteenth"), days(5555, "All fives"), weeks(787, "Tau Day, palindrome"), weeks(815, "On Jan 10"), weeks(820, "Valentine's Day"),
            secs(500_000_000L, "500,000,000 seconds", "April Fools' Day", z), weeks(838, "Juneteenth, palindrome"), days(6000, "Halloween"),
            weeks(878, "On Mar 26, palindrome"), weeks(919, "On Jan 7, palindrome"), days(6666, "All sixes"), weeks(1000, "Also 7,000 days"),
            secs(600_000_000L, "10,000,000 minutes", "Round", z), days(7117, "Thanksgiving, palindrome"), days(7777, "Also 1,111 weeks"),
            days(8128, "Perfect number"), days(8192, "2 to the 13th"), days(8200, "Berlin Wall anniversary"), days(8228, "Pearl Harbor Day, palindrome"),
            days(8400, "Also 1,200 weeks, on the anniversary"), days(10000, "Round"), months(300, "25th anniversary"),
            planet(10759.22, "1 Saturn year", "Veterans Day", z), days(10601, "D-Day, 6/6, palindrome"),
            secs(1_000_000_000L, "1,000,000,000 seconds", "The big one", z), months(444, "37th anniversary"), days(12621, "Wright brothers' flight, palindrome"),
            days(14141, "Valentine's Day, palindrome"), days(14900, "Pi Day"),
        };
    }

    private static Milestone at(String label, String note, LocalDate d, ZoneId z) { return new Milestone(label, note, d, d.atStartOfDay(z).toInstant()); }
    // Day, week and month milestones are calendar dates; their instant is filled in by put() with the right zone.
    private static Milestone days(long d, String note) { return new Milestone(n(d) + " days", note, START.plusDays(d), null); }
    private static Milestone weeks(long w, String note) { return new Milestone(n(w) + " weeks", note, START.plusWeeks(w), null); }
    private static Milestone months(long m, String note) { return new Milestone(m + " months", note, START.plusMonths(m), null); }
    private static Milestone planet(double days, String label, String note, ZoneId z) { return at(label, note, START.plusDays((long) Math.floor(days)), z); }
    private static Milestone secs(long s, String label, String note, ZoneId z) {
        Instant i = START_TIME.toInstant().plusSeconds(s);
        return new Milestone(label, note, i.atZone(z).toLocalDate(), i);
    }
    private static void put(Map<String, Milestone> map, Milestone m, ZoneId z) {
        map.putIfAbsent(m.label, at(m.label, noteFor(m.date, m.note == null ? "Round" : m.note), m.date, z));
    }

    /** Curated entries built by days()/weeks()/months() have no instant yet; give them one. */
    static Milestone fix(Milestone m, ZoneId z) { return m.instant != null ? m : at(m.label, m.note, m.date, z); }
}
