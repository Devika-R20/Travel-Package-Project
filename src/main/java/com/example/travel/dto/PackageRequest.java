package com.example.travel.dto;

import com.example.travel.model.Category;

/**
 * Validated request values. A null component means "not sent"
 * (always non-null for POST and PUT, because every field is required there).
 */
public record PackageRequest(
        String name,
        String destination,
        Category category,
        Double pricePerPerson,
        Integer durationDays,
        Boolean includesFlight) {
}
