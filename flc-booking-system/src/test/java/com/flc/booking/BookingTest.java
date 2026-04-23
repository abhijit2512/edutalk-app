package com.flc.booking;

import com.flc.booking.enums.BookingStatus;
import com.flc.booking.enums.LessonType;
import com.flc.booking.exception.DuplicateBookingException;
import com.flc.booking.exception.LessonFullException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

class BookingTest {

    private LeisureCentre centre;

    @BeforeEach
    void setUp() {
        centre = new LeisureCentre("Test Centre");
        centre.getTimetable().generate(
            LocalDate.of(2025, 1, 4), 2,
            Arrays.asList(
                LessonType.YOGA, LessonType.ZUMBA, LessonType.AQUACISE,
                LessonType.BOX_FIT, LessonType.BODY_BLITZ));
    }

    @Test
    void memberCanBookLesson() {
        Member alice = centre.registerMember("Alice", "a@x");
        Booking b = centre.book(alice.getId(), 1);
        assertEquals(BookingStatus.ACTIVE, b.getStatus());
        assertEquals(1, alice.getActiveBookings().size());
    }

    @Test
    void lessonCapacityIsFour() {
        Member m1 = centre.registerMember("A", "a@x");
        Member m2 = centre.registerMember("B", "b@x");
        Member m3 = centre.registerMember("C", "c@x");
        Member m4 = centre.registerMember("D", "d@x");
        Member m5 = centre.registerMember("E", "e@x");

        centre.book(m1.getId(), 1);
        centre.book(m2.getId(), 1);
        centre.book(m3.getId(), 1);
        centre.book(m4.getId(), 1);

        assertThrows(LessonFullException.class,
            () -> centre.book(m5.getId(), 1));
    }

    @Test
    void duplicateBookingIsRejected() {
        Member alice = centre.registerMember("Alice", "a@x");
        centre.book(alice.getId(), 1);
        assertThrows(DuplicateBookingException.class,
            () -> centre.book(alice.getId(), 1));
    }

    @Test
    void memberCanBookMultipleDifferentLessons() {
        Member alice = centre.registerMember("Alice", "a@x");
        centre.book(alice.getId(), 1);
        centre.book(alice.getId(), 2);
        centre.book(alice.getId(), 3);
        assertEquals(3, alice.getActiveBookings().size());
    }

    @Test
    void cancellingBookingFreesSeat() {
        Member m1 = centre.registerMember("A", "a@x");
        Member m2 = centre.registerMember("B", "b@x");
        Member m3 = centre.registerMember("C", "c@x");
        Member m4 = centre.registerMember("D", "d@x");
        Member m5 = centre.registerMember("E", "e@x");

        Booking b1 = centre.book(m1.getId(), 1);
        centre.book(m2.getId(), 1);
        centre.book(m3.getId(), 1);
        centre.book(m4.getId(), 1);

        centre.cancelBooking(b1.getId());

        assertDoesNotThrow(() -> centre.book(m5.getId(), 1));
    }

    @Test
    void cancelledBookingAllowsSameMemberToRebook() {
        Member alice = centre.registerMember("Alice", "a@x");
        Booking b = centre.book(alice.getId(), 1);
        centre.cancelBooking(b.getId());
        assertDoesNotThrow(() -> centre.book(alice.getId(), 1));
    }

    @Test
    void changeBookingMovesMemberToNewLesson() {
        Member alice = centre.registerMember("Alice", "a@x");
        Booking original = centre.book(alice.getId(), 1);
        Booking moved = centre.changeBooking(original.getId(), 2);

        assertEquals(BookingStatus.CANCELLED, original.getStatus());
        assertEquals(BookingStatus.ACTIVE, moved.getStatus());
        assertEquals(2, moved.getLesson().getId());
    }

    @Test
    void changeBookingFailsWhenTargetFull() {
        Member m1 = centre.registerMember("A", "a@x");
        Member m2 = centre.registerMember("B", "b@x");
        Member m3 = centre.registerMember("C", "c@x");
        Member m4 = centre.registerMember("D", "d@x");
        Member m5 = centre.registerMember("E", "e@x");

        centre.book(m1.getId(), 2);
        centre.book(m2.getId(), 2);
        centre.book(m3.getId(), 2);
        centre.book(m4.getId(), 2);

        Booking m5Booking = centre.book(m5.getId(), 1);

        assertThrows(LessonFullException.class,
            () -> centre.changeBooking(m5Booking.getId(), 2));
        // original still active
        assertTrue(m5Booking.isActive());
    }
}
