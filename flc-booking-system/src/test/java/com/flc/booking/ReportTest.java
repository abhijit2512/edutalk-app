package com.flc.booking;

import com.flc.booking.enums.LessonType;
import com.flc.booking.report.IncomeReport;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ReportTest {

    private LeisureCentre centre;

    @BeforeEach
    void setUp() {
        centre = new LeisureCentre("Test");
        centre.getTimetable().generate(
            LocalDate.of(2020, 1, 4), 4,
            Arrays.asList(
                LessonType.YOGA, LessonType.ZUMBA, LessonType.AQUACISE,
                LessonType.BOX_FIT, LessonType.BODY_BLITZ));
    }

    @Test
    void incomePerTypeSumsBookingsAcrossLessons() {
        Member a = centre.registerMember("A", "a@x");
        Member b = centre.registerMember("B", "b@x");

        // Lessons 1 and 6 are of the same type (5-type cycle offset back to
        // YOGA on the 6th slot). Verify by reading actual types.
        Lesson l1 = centre.getTimetable().findById(1);
        Lesson l2 = centre.getTimetable().findById(2);

        centre.book(a.getId(), l1.getId());
        centre.book(b.getId(), l1.getId());
        centre.book(a.getId(), l2.getId());

        IncomeReport rpt = centre.incomeReport();
        Map<LessonType, Double> totals = rpt.incomeByType();

        assertEquals(
            2 * l1.getType().getPrice(),
            (double) totals.get(l1.getType()),
            1e-9,
            "Expected two bookings counted towards " + l1.getType());

        assertTrue(totals.get(l2.getType())
            >= l2.getType().getPrice());
    }

    @Test
    void highestEarningTypeReturnedCorrectly() {
        Member a = centre.registerMember("A", "a@x");
        Member b = centre.registerMember("B", "b@x");
        Member c = centre.registerMember("C", "c@x");
        Member d = centre.registerMember("D", "d@x");

        // Fill lesson 3 (AQUACISE - highest price £15) with 4 bookings.
        Lesson aquacise = centre.getTimetable().findById(3);
        assertEquals(LessonType.AQUACISE, aquacise.getType());
        centre.book(a.getId(), 3);
        centre.book(b.getId(), 3);
        centre.book(c.getId(), 3);
        centre.book(d.getId(), 3);

        IncomeReport rpt = centre.incomeReport();
        assertEquals(LessonType.AQUACISE, rpt.highestEarningType());
    }

    @Test
    void attendanceReportCoversRequestedDays() {
        Member a = centre.registerMember("A", "a@x");
        centre.book(a.getId(), 1);

        String out = centre.attendanceReport(8).render();
        assertTrue(out.contains("Attendance"));
        // 4 weekends generated => 8 days available; all 8 should appear.
        assertTrue(out.contains("2020-01-04"));
        assertTrue(out.contains("2020-01-05"));
    }

    @Test
    void incomeReportRendersAllLessonTypes() {
        String out = centre.incomeReport().render();
        for (LessonType t : LessonType.values()) {
            assertTrue(out.contains(t.getDisplayName()),
                "missing type in report: " + t);
        }
    }
}
