package com.oota.model;

import jakarta.persistence.*;
import java.time.Duration;
import java.time.Instant;

/** Cooked food spoils fastest, and its limit depends on how it is stored. */
@Entity
public class CookedMeal extends Donation {
    @Enumerated(EnumType.STRING)
    private Storage storage;

    protected CookedMeal() { }

    public CookedMeal(Donor donor, String title, Diet diet, int servings,
                      Instant cookedAt, Instant pickupBy, Storage storage) {
        super(donor, title, diet, servings, cookedAt, pickupBy);
        this.storage = storage;
    }

    /** CONSTRUCTOR OVERLOADING: food is assumed to be at room temperature unless stated. */
    public CookedMeal(Donor donor, String title, Diet diet, int servings, Instant cookedAt, Instant pickupBy) {
        this(donor, title, diet, servings, cookedAt, pickupBy, Storage.ROOM_TEMPERATURE);
    }

    @Override
    public FoodType getFoodType() { return FoodType.COOKED; }

    @Override
    public Instant getSafeUntil() {
        return getPreparedAt().plus(Duration.ofHours(storage == Storage.REFRIGERATED ? 24 : 4));
    }

    @Override
    public String getHandlingAdvice() {
        return storage == Storage.REFRIGERATED
                ? "Keep chilled on the way and reheat until steaming before serving."
                : "Carry in clean, covered containers and serve soon after pickup.";
    }

    @Override
    protected Duration getUrgentWindow() { return Duration.ofHours(1); }

    public Storage getStorage() { return storage; }
}
