package com.flc.booking.report;

import com.flc.booking.Lesson;
import com.flc.booking.Timetable;
import com.flc.booking.enums.LessonType;

import java.util.EnumMap;
import java.util.Map;

/**
 * Report 2: total income per {@link LessonType} (summing all lessons of the
 * same type) plus the single highest-earning type.
 */
public class IncomeReport {

    private final Timetable timetable;

    public IncomeReport(Timetable timetable) {
        this.timetable = timetable;
    }

    public Map<LessonType, Double> incomeByType() {
        Map<LessonType, Double> totals = new EnumMap<>(LessonType.class);
        for (LessonType t : LessonType.values()) {
            totals.put(t, 0.0);
        }
        for (Lesson l : timetable.getAllLessons()) {
            totals.merge(l.getType(), l.getTotalIncome(), Double::sum);
        }
        return totals;
    }

    public LessonType highestEarningType() {
        Map<LessonType, Double> totals = incomeByType();
        LessonType best = null;
        double max = -1;
        for (Map.Entry<LessonType, Double> e : totals.entrySet()) {
            if (e.getValue() > max) {
                max = e.getValue();
                best = e.getKey();
            }
        }
        return best;
    }

    public String render() {
        Map<LessonType, Double> totals = incomeByType();
        LessonType best = highestEarningType();

        StringBuilder sb = new StringBuilder();
        sb.append("=== Income Report ===\n");
        for (Map.Entry<LessonType, Double> e : totals.entrySet()) {
            sb.append(String.format("  %-10s  £%.2f%n",
                e.getKey().getDisplayName(), e.getValue()));
        }
        sb.append(String.format("%nHighest-earning exercise: %s (£%.2f)%n",
            best.getDisplayName(), totals.get(best)));
        return sb.toString();
    }
}
