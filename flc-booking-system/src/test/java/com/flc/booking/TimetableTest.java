package com.flc.booking;

import com.flc.booking.enums.LessonType;
import com.flc.booking.exception.LessonNotFoundException;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TimetableTest {

    private static final List<LessonType> CYCLE = Arrays.asList(
        LessonType.YOGA, LessonType.ZUMBA, LessonType.AQUACISE,
        LessonType.BOX_FIT, LessonType.BODY_BLITZ);

    @Test
    void generatesSixLessonsPerWeekend() {
        Timetable t = new Timetable();
        t.generate(LocalDate.of(2025, 1, 4), 1, CYCLE);
        assertEquals(6, t.size());
    }

    @Test
    void generatesEightWeekendsOf48Lessons() {
        Timetable t = new Timetable();
        t.generate(LocalDate.of(2025, 1, 4), 8, CYCLE);
        assertEquals(48, t.size());
    }

    @Test
    void allLessonsAreOnSaturdayOrSunday() {
        Timetable t = new Timetable();
        t.generate(LocalDate.of(2025, 1, 4), 4, CYCLE);
        for (Lesson l : t.getAllLessons()) {
            DayOfWeek dow = l.getDate().getDayOfWeek();
            assertTrue(dow == DayOfWeek.SATURDAY || dow == DayOfWeek.SUNDAY,
                "unexpected day " + dow);
        }
    }

    @Test
    void anchorsToFirstSaturdayOnOrAfterStart() {
        // 2025-01-01 is a Wednesday; first Saturday on/after is 2025-01-04.
        Timetable t = new Timetable();
        t.generate(LocalDate.of(2025, 1, 1), 1, CYCLE);
        assertEquals(LocalDate.of(2025, 1, 4),
            t.getAllLessons().get(0).getDate());
    }

    @Test
    void lookupByDayReturnsThreeLessonsPerDay() {
        Timetable t = new Timetable();
        t.generate(LocalDate.of(2025, 1, 4), 2, CYCLE);
        assertEquals(3, t.getLessonsByDay(LocalDate.of(2025, 1, 4)).size());
        assertEquals(3, t.getLessonsByDay(LocalDate.of(2025, 1, 5)).size());
    }

    @Test
    void lookupByTypeFiltersCorrectly() {
        Timetable t = new Timetable();
        t.generate(LocalDate.of(2025, 1, 4), 8, CYCLE);
        List<Lesson> yoga = t.getLessonsByType(LessonType.YOGA);
        assertFalse(yoga.isEmpty());
        for (Lesson l : yoga) {
            assertEquals(LessonType.YOGA, l.getType());
        }
    }

    @Test
    void findByIdThrowsWhenMissing() {
        Timetable t = new Timetable();
        t.generate(LocalDate.of(2025, 1, 4), 1, CYCLE);
        assertThrows(LessonNotFoundException.class, () -> t.findById(9999));
    }

    @Test
    void rejectsWeekdayDirectConstruction() {
        assertThrows(IllegalArgumentException.class,
            () -> new Lesson(1, LessonType.YOGA,
                LocalDate.of(2025, 1, 1),
                com.flc.booking.enums.TimeSlot.MORNING));
    }
}
