package com.oota.model;

import jakarta.persistence.Entity;
import java.time.Duration;
import java.time.Instant;

/** Sealed food is safe until the best-before date printed on the pack. */
@Entity
public class PackagedFood extends Donation {
    private Instant bestBefore;

    protected PackagedFood() { }

    public PackagedFood(Donor donor, String title, Diet diet, int servings, Instant pickupBy, Instant bestBefore) {
        super(donor, title, diet, servings, Instant.now(), pickupBy);
        this.bestBefore = bestBefore;
    }

    @Override
    public FoodType getFoodType() { return FoodType.PACKAGED; }

    @Override
    public Instant getSafeUntil() { return bestBefore; }

    @Override
    public String getHandlingAdvice() { return "Check that seals are intact and store in a dry place."; }

    @Override
    protected Duration getUrgentWindow() { return Duration.ofHours(12); }
}
