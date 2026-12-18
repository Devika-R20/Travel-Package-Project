package com.example.travel.model;

public class TravelPackage {
    private final long id;
    private String name;
    private String destination;
    private Category category;
    private double pricePerPerson;
    private int durationDays;
    private boolean includesFlight;

    public TravelPackage(long id) {
        this.id = id;
    }

    public long getId() { return id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }

    public Category getCategory() { return category; }
    public void setCategory(Category category) { this.category = category; }

    public double getPricePerPerson() { return pricePerPerson; }
    public void setPricePerPerson(double pricePerPerson) { this.pricePerPerson = pricePerPerson; }

    public int getDurationDays() { return durationDays; }
    public void setDurationDays(int durationDays) { this.durationDays = durationDays; }

    public boolean isIncludesFlight() { return includesFlight; }
    public void setIncludesFlight(boolean includesFlight) { this.includesFlight = includesFlight; }
}
