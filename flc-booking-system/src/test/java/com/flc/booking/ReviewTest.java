package com.flc.booking;

import com.flc.booking.enums.LessonType;
import com.flc.booking.enums.Rating;
import com.flc.booking.exception.ReviewNotAllowedException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

class ReviewTest {

    private LeisureCentre centre;

    @BeforeEach
    void setUp() {
        centre = new LeisureCentre("Test");
        // Start far in the past so the lessons count as "already happened"
        // relative to LocalDate.now().
        centre.getTimetable().generate(
            LocalDate.of(2020, 1, 4), 2,
            Arrays.asList(
                LessonType.YOGA, LessonType.ZUMBA, LessonType.AQUACISE,
                LessonType.BOX_FIT, LessonType.BODY_BLITZ));
    }

    @Test
    void memberCanReviewLessonTheyBooked() {
        Member alice = centre.registerMember("Alice", "a@x");
        centre.book(alice.getId(), 1);
        Review r = centre.addReview(alice.getId(), 1, 5, "Loved it");
        assertEquals(Rating.VERY_SATISFIED, r.getRating());
    }

    @Test
    void memberCannotReviewLessonTheyDidNotBook() {
        Member alice = centre.registerMember("Alice", "a@x");
        assertThrows(ReviewNotAllowedException.class,
            () -> centre.addReview(alice.getId(), 1, 5, "no"));
    }

    @Test
    void ratingOutOfRangeIsRejected() {
        Member alice = centre.registerMember("Alice", "a@x");
        centre.book(alice.getId(), 1);
        assertThrows(IllegalArgumentException.class,
            () -> centre.addReview(alice.getId(), 1, 6, "bad"));
        assertThrows(IllegalArgumentException.class,
            () -> centre.addReview(alice.getId(), 1, 0, "bad"));
    }

    @Test
    void futureLessonCannotBeReviewed() {
        LeisureCentre future = new LeisureCentre("F");
        // generate() advances to the first Saturday on/after start.
        future.getTimetable().generate(
            LocalDate.now().plusDays(14), 1,
            Arrays.asList(LessonType.YOGA, LessonType.ZUMBA, LessonType.AQUACISE));
        Member bob = future.registerMember("Bob", "b@x");
        future.book(bob.getId(), 1);
        assertThrows(ReviewNotAllowedException.class,
            () -> future.addReview(bob.getId(), 1, 4, "can't yet"));
    }

    @Test
    void averageRatingComputedAcrossReviews() {
        Member a = centre.registerMember("A", "a@x");
        Member b = centre.registerMember("B", "b@x");
        Member c = centre.registerMember("C", "c@x");
        centre.book(a.getId(), 1);
        centre.book(b.getId(), 1);
        centre.book(c.getId(), 1);
        centre.addReview(a.getId(), 1, 5, "");
        centre.addReview(b.getId(), 1, 3, "");
        centre.addReview(c.getId(), 1, 4, "");
        Lesson lesson = centre.getTimetable().findById(1);
        assertEquals(4.0, lesson.getAverageRating(), 1e-9);
    }
}
