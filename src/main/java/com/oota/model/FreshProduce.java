package com.oota.model;

import jakarta.persistence.Entity;
import java.time.Duration;
import java.time.Instant;

/** Raw fruit and vegetables: safe for three days from harvest or purchase. */
@Entity
public class FreshProduce extends Donation {
    private static final Duration SHELF_LIFE = Duration.ofDays(3);

    protected FreshProduce() { }

    public FreshProduce(Donor donor, String title, Diet diet, int servings, Instant harvestedAt, Instant pickupBy) {
        super(donor, title, diet, servings, harvestedAt, pickupBy);
    }

    @Override
    public FoodType getFoodType() { return FoodType.PRODUCE; }

    @Override
    public Instant getSafeUntil() { return getPreparedAt().plus(SHELF_LIFE); }

    @Override
    public String getHandlingAdvice() { return "Wash before use and remove any damaged pieces."; }

    @Override
    protected Duration getUrgentWindow() { return Duration.ofHours(6); }
}
