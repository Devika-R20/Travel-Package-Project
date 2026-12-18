package com.example.travel.model;

public enum Category {
    Beach, Hill, Heritage, Adventure, Pilgrimage;

    /** Case-sensitive lookup. Returns null when the value is not a category. */
    public static Category fromValue(String value) {
        for (Category c : values()) {
            if (c.name().equals(value)) return c;
        }
        return null;
    }
}
