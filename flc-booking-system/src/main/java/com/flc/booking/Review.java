package com.flc.booking;

import com.flc.booking.enums.Rating;

import java.util.Objects;

public class Review {

    private final Member member;
    private final Lesson lesson;
    private final Rating rating;
    private final String comment;

    public Review(Member member, Lesson lesson, Rating rating, String comment) {
        this.member = Objects.requireNonNull(member);
        this.lesson = Objects.requireNonNull(lesson);
        this.rating = Objects.requireNonNull(rating);
        this.comment = comment == null ? "" : comment;
    }

    public Member getMember() {
        return member;
    }

    public Lesson getLesson() {
        return lesson;
    }

    public Rating getRating() {
        return rating;
    }

    public String getComment() {
        return comment;
    }

    @Override
    public String toString() {
        return String.format("Review[%s on %s: %d/5 - %s]",
            member.getName(), lesson.describe(), rating.getValue(), comment);
    }
}
