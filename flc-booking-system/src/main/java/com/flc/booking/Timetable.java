package com.flc.booking;

import com.flc.booking.enums.LessonType;
import com.flc.booking.enums.TimeSlot;
import com.flc.booking.exception.LessonNotFoundException;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Timetable {

    private final List<Lesson> lessons = new ArrayList<>();
    private int nextLessonId = 1;

    /**
     * Generate {@code weekendCount} weekends of lessons starting from the
     * first Saturday on or after {@code start}. Each day gets 3 lessons
     * (morning, afternoon, evening), cycling through the provided types.
     */
    public void generate(LocalDate start, int weekendCount, List<LessonType> cycle) {
        if (weekendCount <= 0) {
            throw new IllegalArgumentException("weekendCount must be positive");
        }
        if (cycle == null || cycle.isEmpty()) {
            throw new IllegalArgumentException("cycle must have at least one type");
        }
        LocalDate saturday = start;
        while (saturday.getDayOfWeek() != DayOfWeek.SATURDAY) {
            saturday = saturday.plusDays(1);
        }

        int typeIdx = 0;
        TimeSlot[] slots = TimeSlot.values();
        for (int w = 0; w < weekendCount; w++) {
            for (int dayOffset = 0; dayOffset < 2; dayOffset++) {
                LocalDate day = saturday.plusDays(dayOffset);
                for (TimeSlot slot : slots) {
                    LessonType type = cycle.get(typeIdx % cycle.size());
                    typeIdx++;
                    lessons.add(new Lesson(nextLessonId++, type, day, slot));
                }
            }
            saturday = saturday.plusWeeks(1);
        }
    }

    public List<Lesson> getAllLessons() {
        return Collections.unmodifiableList(lessons);
    }

    public List<Lesson> getLessonsByDay(LocalDate date) {
        List<Lesson> result = new ArrayList<>();
        for (Lesson l : lessons) {
            if (l.getDate().equals(date)) result.add(l);
        }
        return result;
    }

    public List<Lesson> getLessonsByType(LessonType type) {
        List<Lesson> result = new ArrayList<>();
        for (Lesson l : lessons) {
            if (l.getType() == type) result.add(l);
        }
        return result;
    }

    public Lesson findById(int id) {
        for (Lesson l : lessons) {
            if (l.getId() == id) return l;
        }
        throw new LessonNotFoundException("No lesson with id " + id);
    }

    public int size() {
        return lessons.size();
    }
}
