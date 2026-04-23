package com.flc.booking;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Member {

    private final int id;
    private final String name;
    private final String email;
    private final List<Booking> bookings = new ArrayList<>();

    public Member(int id, String name, String email) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Member name cannot be blank");
        }
        this.id = id;
        this.name = name;
        this.email = email;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    void addBooking(Booking booking) {
        bookings.add(booking);
    }

    public List<Booking> getBookings() {
        return Collections.unmodifiableList(bookings);
    }

    public List<Booking> getActiveBookings() {
        List<Booking> active = new ArrayList<>();
        for (Booking b : bookings) {
            if (b.isActive()) {
                active.add(b);
            }
        }
        return active;
    }

    public boolean hasActiveBookingFor(Lesson lesson) {
        for (Booking b : bookings) {
            if (b.isActive() && b.getLesson().equals(lesson)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Member)) return false;
        Member member = (Member) o;
        return id == member.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return String.format("Member#%d(%s)", id, name);
    }
}
