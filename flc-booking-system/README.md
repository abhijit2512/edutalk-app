# Furzefield Leisure Centre - Booking System

Java booking system for weekend group exercise lessons (Yoga, Zumba, Aquacise,
Box Fit, Body Blitz). Self-contained; no external database; runs in the
terminal via `System.out` / `System.in`.

## Requirements coverage

- Lessons on Saturday and Sunday only; 3 slots per day (morning / afternoon / evening).
- 5 distinct exercise types, each with a fixed price.
- Capacity of 4 members per lesson, enforced by `Lesson.book`.
- Members can view the timetable by day or by exercise type.
- Members can book many lessons, change a booking, or cancel a booking before it happens.
- Duplicate bookings (same member, same lesson) are rejected.
- After a lesson has taken place, members can leave a 1-5 rating and a review.
- Reports:
  - Attendance & rating report for the first 8 lesson-days.
  - Income-per-type report highlighting the highest-earning exercise.
- 8 weekends (48 lessons) pre-generated in the seed.
- 4 demo members pre-registered; additional members can be added from the menu.

## Build / run / test

```bash
cd flc-booking-system

# Run tests
mvn test

# Build the runnable jar
mvn -DskipTests package

# Run
java -jar target/flc-booking-system.jar
```

The jar sets `Main-Class: com.flc.booking.Main`, so `java -jar` launches the
interactive menu directly.

## Project layout

```
flc-booking-system/
├── pom.xml
├── README.md
├── docs/
│   ├── class-diagram.puml    # PlantUML source
│   └── class-diagram.md      # Textual overview + design-pattern notes
├── src/
│   ├── main/java/com/flc/booking/
│   │   ├── LeisureCentre.java       # facade
│   │   ├── Timetable.java
│   │   ├── Lesson.java
│   │   ├── Member.java
│   │   ├── Booking.java
│   │   ├── Review.java
│   │   ├── Main.java
│   │   ├── enums/{LessonType,TimeSlot,Rating,BookingStatus}.java
│   │   ├── exception/*.java
│   │   └── report/{AttendanceReport,IncomeReport}.java
│   └── test/java/com/flc/booking/
│       ├── TimetableTest.java
│       ├── BookingTest.java
│       ├── ReviewTest.java
│       ├── ReportTest.java
│       └── MemberTest.java
```

## Design notes

- **Facade**: `LeisureCentre` is the single entry point for all member-facing
  operations, keeping `Main` small and keeping the domain classes free of
  wiring concerns.
- **Encapsulation**: mutation of `Lesson.bookings`, `Member.bookings`,
  `Booking.status`, and `Lesson.reviews` happens through package-private
  methods only; external code goes through `LeisureCentre`.
- **Type-safe enums** (`LessonType`, `TimeSlot`, `Rating`, `BookingStatus`)
  replace magic numbers / strings at the boundary of the domain.
- **Defensive constructors**: `Lesson` rejects weekday dates; `Member` rejects
  blank names; `Rating.fromValue` rejects values outside 1..5.
- **Exception hierarchy**: every domain violation extends `BookingException`,
  so `Main` has one `catch` to report any user-visible failure.
