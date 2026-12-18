package com.example.travel.dto;

import com.example.travel.model.TravelPackage;

public record PackageResponse(
        long id,
        String name,
        String destination,
        String category,
        Number pricePerPerson,
        int durationDays,
        boolean includesFlight) {

    public static PackageResponse from(TravelPackage p) {
        double price = p.getPricePerPerson();
        // Whole prices are written as 18500, not 18500.0
        Number shown = (price == Math.rint(price) && Math.abs(price) < 1e15) ? (Number) (long) price : (Number) price;
        return new PackageResponse(
                p.getId(),
                p.getName(),
                p.getDestination(),
                p.getCategory().name(),
                shown,
                p.getDurationDays(),
                p.isIncludesFlight());
    }
}
