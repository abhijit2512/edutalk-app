package com.flc.booking;

import com.flc.booking.exception.MemberNotFoundException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MemberTest {

    @Test
    void blankNameRejected() {
        assertThrows(IllegalArgumentException.class,
            () -> new Member(1, "", "x@y"));
        assertThrows(IllegalArgumentException.class,
            () -> new Member(1, "   ", "x@y"));
        assertThrows(IllegalArgumentException.class,
            () -> new Member(1, null, "x@y"));
    }

    @Test
    void newMemberHasNoBookings() {
        Member m = new Member(1, "Alice", "a@x");
        assertTrue(m.getBookings().isEmpty());
        assertTrue(m.getActiveBookings().isEmpty());
    }

    @Test
    void registrationAssignsUniqueIds() {
        LeisureCentre c = new LeisureCentre("X");
        Member a = c.registerMember("A", "a@x");
        Member b = c.registerMember("B", "b@x");
        assertNotEquals(a.getId(), b.getId());
    }

    @Test
    void findUnknownMemberThrows() {
        LeisureCentre c = new LeisureCentre("X");
        assertThrows(MemberNotFoundException.class, () -> c.findMember(42));
    }

    @Test
    void equalityIsByIdOnly() {
        Member a = new Member(1, "A", "a@x");
        Member b = new Member(1, "Different Name", "b@x");
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }
}
