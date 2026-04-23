# UML Class Diagram - Textual Overview

The canonical diagram source is [`class-diagram.puml`](class-diagram.puml).
Render with any PlantUML tool, e.g.:

    plantuml docs/class-diagram.puml

## Package structure

    com.flc.booking                -- core domain + Main
    com.flc.booking.enums          -- LessonType, TimeSlot, Rating, BookingStatus
    com.flc.booking.exception      -- BookingException + subtypes
    com.flc.booking.report         -- AttendanceReport, IncomeReport

## Key associations

- `LeisureCentre` aggregates one `Timetable` and many `Member`s (facade).
- `Timetable` contains 0..n `Lesson`s (composition).
- `Lesson` holds up to 4 active `Booking`s (capacity invariant) and any number of `Review`s.
- `Member` holds its own `Booking`s for lookup.
- `Booking` links one `Member` to one `Lesson` and carries a `BookingStatus`.
- `Review` links one `Member` to one `Lesson` with a `Rating`.

## Design principles / patterns used

| Principle / Pattern          | Where                                                    |
|------------------------------|----------------------------------------------------------|
| Facade                       | `LeisureCentre` hides the internals from `Main`          |
| Information hiding           | Package-private `book()` / `addReview()` / `cancel()`    |
| Type-safe enums              | `LessonType`, `TimeSlot`, `Rating`, `BookingStatus`      |
| Single responsibility        | Separate `AttendanceReport` vs `IncomeReport`            |
| Fail fast                    | Constructor checks + domain exceptions                   |
| Open/Closed (for reports)    | Add a new report class without touching existing code    |
