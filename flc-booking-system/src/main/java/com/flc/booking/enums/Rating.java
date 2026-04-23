package com.flc.booking.enums;

public enum Rating {
    VERY_DISSATISFIED(1, "Very dissatisfied"),
    DISSATISFIED(2, "Dissatisfied"),
    OK(3, "Ok"),
    SATISFIED(4, "Satisfied"),
    VERY_SATISFIED(5, "Very Satisfied");

    private final int value;
    private final String displayName;

    Rating(int value, String displayName) {
        this.value = value;
        this.displayName = displayName;
    }

    public int getValue() {
        return value;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static Rating fromValue(int value) {
        for (Rating r : values()) {
            if (r.value == value) {
                return r;
            }
        }
        throw new IllegalArgumentException(
            "Rating must be between 1 and 5, got: " + value);
    }
}
