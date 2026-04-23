package com.flc.booking;

import com.flc.booking.enums.LessonType;
import com.flc.booking.enums.TimeSlot;
import com.flc.booking.exception.DuplicateBookingException;
import com.flc.booking.exception.LessonFullException;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Lesson {

    public static final int MAX_CAPACITY = 4;

    private final int id;
    private final LessonType type;
    private final LocalDate date;
    private final TimeSlot timeSlot;
    private final List<Booking> bookings = new ArrayList<>();
    private final List<Review> reviews = new ArrayList<>();

    public Lesson(int id, LessonType type, LocalDate date, TimeSlot timeSlot) {
        DayOfWeek dow = date.getDayOfWeek();
        if (dow != DayOfWeek.SATURDAY && dow != DayOfWeek.SUNDAY) {
            throw new IllegalArgumentException(
                "Lessons only run on Saturday or Sunday, got: " + dow);
        }
        this.id = id;
        this.type = Objects.requireNonNull(type);
        this.date = Objects.requireNonNull(date);
        this.timeSlot = Objects.requireNonNull(timeSlot);
    }

    public int getId() {
        return id;
    }

    public LessonType getType() {
        return type;
    }

    public LocalDate getDate() {
        return date;
    }

    public TimeSlot getTimeSlot() {
        return timeSlot;
    }

    public double getPrice() {
        return type.getPrice();
    }

    public int getActiveBookingCount() {
        int count = 0;
        for (Booking b : bookings) {
            if (b.isActive()) count++;
        }
        return count;
    }

    public boolean hasSpace() {
        return getActiveBookingCount() < MAX_CAPACITY;
    }

    public boolean isFull() {
        return !hasSpace();
    }

    Booking book(Member member, int bookingId) {
        if (isFull()) {
            throw new LessonFullException(
                "Lesson " + describe() + " is full (capacity " + MAX_CAPACITY + ")");
        }
        if (member.hasActiveBookingFor(this)) {
            throw new DuplicateBookingException(
                "Member " + member.getName() + " already booked " + describe());
        }
        Booking booking = new Booking(bookingId, member, this);
        bookings.add(booking);
        member.addBooking(booking);
        return booking;
    }

    public List<Booking> getBookings() {
        return Collections.unmodifiableList(bookings);
    }

    public List<Booking> getActiveBookings() {
        List<Booking> active = new ArrayList<>();
        for (Booking b : bookings) {
            if (b.isActive()) active.add(b);
        }
        return active;
    }

    void addReview(Review review) {
        reviews.add(review);
    }

    public List<Review> getReviews() {
        return Collections.unmodifiableList(reviews);
    }

    public double getAverageRating() {
        if (reviews.isEmpty()) return 0.0;
        double sum = 0;
        for (Review r : reviews) {
            sum += r.getRating().getValue();
        }
        return sum / reviews.size();
    }

    public double getTotalIncome() {
        return getActiveBookingCount() * type.getPrice();
    }

    public String describe() {
        return String.format("%s on %s (%s)",
            type.getDisplayName(), date, timeSlot.getDisplayName());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Lesson)) return false;
        Lesson lesson = (Lesson) o;
        return id == lesson.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return String.format("Lesson#%d[%s]", id, describe());
    }
}
