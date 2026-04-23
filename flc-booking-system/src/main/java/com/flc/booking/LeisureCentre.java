package com.flc.booking;

import com.flc.booking.enums.LessonType;
import com.flc.booking.enums.Rating;
import com.flc.booking.exception.BookingNotFoundException;
import com.flc.booking.exception.MemberNotFoundException;
import com.flc.booking.exception.ReviewNotAllowedException;
import com.flc.booking.report.AttendanceReport;
import com.flc.booking.report.IncomeReport;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Facade for the booking system. All member-facing actions (registration,
 * booking, changing, cancelling, reviewing, reporting) go through here.
 */
public class LeisureCentre {

    private final String name;
    private final Timetable timetable = new Timetable();
    private final List<Member> members = new ArrayList<>();
    private int nextMemberId = 1;
    private int nextBookingId = 1;

    public LeisureCentre(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public Timetable getTimetable() {
        return timetable;
    }

    public Member registerMember(String name, String email) {
        Member m = new Member(nextMemberId++, name, email);
        members.add(m);
        return m;
    }

    public Member findMember(int id) {
        for (Member m : members) {
            if (m.getId() == id) return m;
        }
        throw new MemberNotFoundException("No member with id " + id);
    }

    public List<Member> getMembers() {
        return Collections.unmodifiableList(members);
    }

    public Booking book(int memberId, int lessonId) {
        Member member = findMember(memberId);
        Lesson lesson = timetable.findById(lessonId);
        return lesson.book(member, nextBookingId++);
    }

    public Booking changeBooking(int bookingId, int newLessonId) {
        Booking booking = findBooking(bookingId);
        if (!booking.isActive()) {
            throw new BookingNotFoundException(
                "Booking " + bookingId + " is not active");
        }
        Lesson newLesson = timetable.findById(newLessonId);
        Member member = booking.getMember();
        Booking newBooking = newLesson.book(member, nextBookingId++);
        booking.cancel();
        return newBooking;
    }

    public void cancelBooking(int bookingId) {
        Booking booking = findBooking(bookingId);
        if (!booking.isActive()) {
            throw new BookingNotFoundException(
                "Booking " + bookingId + " already cancelled");
        }
        booking.cancel();
    }

    public Review addReview(int memberId, int lessonId, int ratingValue, String comment) {
        Member member = findMember(memberId);
        Lesson lesson = timetable.findById(lessonId);
        if (!member.hasActiveBookingFor(lesson)) {
            throw new ReviewNotAllowedException(
                "Member " + member.getName()
                + " did not attend " + lesson.describe());
        }
        if (lesson.getDate().isAfter(LocalDate.now())) {
            throw new ReviewNotAllowedException(
                "Cannot review a lesson that has not happened yet: "
                + lesson.describe());
        }
        Review review = new Review(member, lesson, Rating.fromValue(ratingValue), comment);
        lesson.addReview(review);
        return review;
    }

    public Booking findBooking(int bookingId) {
        for (Member m : members) {
            for (Booking b : m.getBookings()) {
                if (b.getId() == bookingId) return b;
            }
        }
        throw new BookingNotFoundException("No booking with id " + bookingId);
    }

    public List<Lesson> viewTimetableByDay(LocalDate date) {
        return timetable.getLessonsByDay(date);
    }

    public List<Lesson> viewTimetableByType(LessonType type) {
        return timetable.getLessonsByType(type);
    }

    public AttendanceReport attendanceReport(int days) {
        return new AttendanceReport(timetable, days);
    }

    public IncomeReport incomeReport() {
        return new IncomeReport(timetable);
    }
}
