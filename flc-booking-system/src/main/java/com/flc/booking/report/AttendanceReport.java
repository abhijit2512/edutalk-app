package com.flc.booking.report;

import com.flc.booking.Lesson;
import com.flc.booking.Timetable;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Report 1: for each of the first {@code days} lesson-days, list every lesson
 * along with its number of members (active bookings) and average rating.
 */
public class AttendanceReport {

    private final Timetable timetable;
    private final int days;

    public AttendanceReport(Timetable timetable, int days) {
        this.timetable = timetable;
        this.days = days;
    }

    public String render() {
        List<LocalDate> uniqueDays = new ArrayList<>();
        for (Lesson l : timetable.getAllLessons()) {
            if (!uniqueDays.contains(l.getDate())) {
                uniqueDays.add(l.getDate());
            }
            if (uniqueDays.size() >= days) break;
        }
        Collections.sort(uniqueDays);

        StringBuilder sb = new StringBuilder();
        sb.append("=== Attendance & Rating Report (first ")
          .append(days).append(" lesson-days) ===\n");
        for (LocalDate d : uniqueDays) {
            sb.append("\nDate: ").append(d).append(" (")
              .append(d.getDayOfWeek()).append(")\n");
            for (Lesson l : timetable.getLessonsByDay(d)) {
                sb.append(String.format(
                    "  %-10s %-10s  members: %d  avg rating: %s%n",
                    l.getType().getDisplayName(),
                    l.getTimeSlot().getDisplayName(),
                    l.getActiveBookingCount(),
                    formatRating(l.getAverageRating(), l.getReviews().size())));
            }
        }
        return sb.toString();
    }

    private String formatRating(double avg, int count) {
        if (count == 0) return "n/a (no reviews)";
        return String.format("%.2f (%d review%s)",
            avg, count, count == 1 ? "" : "s");
    }
}
