package com.flc.booking.enums;

public enum LessonType {
    YOGA("Yoga", 10.00),
    ZUMBA("Zumba", 12.00),
    AQUACISE("Aquacise", 15.00),
    BOX_FIT("Box Fit", 14.00),
    BODY_BLITZ("Body Blitz", 13.00);

    private final String displayName;
    private final double price;

    LessonType(String displayName, double price) {
        this.displayName = displayName;
        this.price = price;
    }

    public String getDisplayName() {
        return displayName;
    }

    public double getPrice() {
        return price;
    }

    public static LessonType fromDisplayName(String name) {
        for (LessonType t : values()) {
            if (t.displayName.equalsIgnoreCase(name)) {
                return t;
            }
        }
        throw new IllegalArgumentException("Unknown lesson type: " + name);
    }
}
