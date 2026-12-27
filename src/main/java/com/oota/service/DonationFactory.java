package com.oota.service;

import com.oota.dto.Inputs.NewDonation;
import com.oota.model.*;
import java.time.Duration;
import java.time.Instant;

/** Creates the right Donation subclass and checks the food safety rules that apply to all of them. */
public final class DonationFactory {
    private static final Duration MINIMUM_WINDOW = Duration.ofMinutes(30);

    private DonationFactory() { }

    public static Donation create(Donor donor, NewDonation in, Instant now) {
        if (in.servings() > donor.getMaxServingsPerDonation()) {
            throw new BusinessException("Your account can list up to " + donor.getMaxServingsPerDonation()
                    + " servings at a time.");
        }
        Donation donation = switch (in.foodType()) {
            case COOKED -> new CookedMeal(donor, in.title(), in.diet(), in.servings(), prepared(in, now),
                    in.pickupBy(), in.storage() == null ? Storage.ROOM_TEMPERATURE : in.storage());
            case PRODUCE -> new FreshProduce(donor, in.title(), in.diet(), in.servings(), prepared(in, now),
                    in.pickupBy());
            case PACKAGED -> {
                if (in.bestBefore() == null) throw new BusinessException("Enter the best-before date on the pack.");
                yield new PackagedFood(donor, in.title(), in.diet(), in.servings(), in.pickupBy(), in.bestBefore());
            }
        };
        // Polymorphic call: each food type works out its own limit.
        Instant safeUntil = donation.getSafeUntil();
        if (safeUntil.isBefore(now.plus(MINIMUM_WINDOW))) {
            throw new BusinessException("This food is past, or too close to, its safe limit, so it can't be listed.");
        }
        if (in.pickupBy().isBefore(now.plus(MINIMUM_WINDOW))) {
            throw new BusinessException("Allow at least 30 minutes for pickup.");
        }
        if (in.pickupBy().isAfter(safeUntil)) {
            throw new BusinessException("The pickup deadline is later than the safe limit for this food.");
        }
        donation.setPickupLocation(in.address().trim(), in.area().trim(), in.city().trim());
        donation.setDetails(in.description(), in.allergens());
        return donation;
    }

    private static Instant prepared(NewDonation in, Instant now) {
        if (in.preparedAt() == null) throw new BusinessException("Enter when the food was cooked or harvested.");
        if (in.preparedAt().isAfter(now.plusSeconds(60))) {
            throw new BusinessException("The cooked or harvested time can't be in the future.");
        }
        return in.preparedAt();
    }
}
