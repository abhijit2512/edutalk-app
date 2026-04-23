package com.flc.booking;

import com.flc.booking.enums.BookingStatus;

import java.util.Objects;

public class Booking {

    private final int id;
    private final Member member;
    private final Lesson lesson;
    private BookingStatus status;

    Booking(int id, Member member, Lesson lesson) {
        this.id = id;
        this.member = Objects.requireNonNull(member);
        this.lesson = Objects.requireNonNull(lesson);
        this.status = BookingStatus.ACTIVE;
    }

    public int getId() {
        return id;
    }

    public Member getMember() {
        return member;
    }

    public Lesson getLesson() {
        return lesson;
    }

    public BookingStatus getStatus() {
        return status;
    }

    public boolean isActive() {
        return status == BookingStatus.ACTIVE;
    }

    void cancel() {
        this.status = BookingStatus.CANCELLED;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Booking)) return false;
        Booking booking = (Booking) o;
        return id == booking.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return String.format("Booking#%d[%s -> %s, %s]",
            id, member.getName(), lesson.describe(), status);
    }
}
