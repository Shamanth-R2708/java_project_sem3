package com.oota;

import static org.junit.jupiter.api.Assertions.*;

import com.oota.model.*;
import com.oota.service.BusinessException;
import com.oota.service.ImpactCalculator;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Checks the rules that live in the domain classes, without a server or database. */
class DomainTest {
    private final Instant now = Instant.now();
    private final IndividualDonor donor = new IndividualDonor("Asha", " Asha@Example.com ", "hash", "9000000000");
    private final Ngo ngo = new Ngo("Shelter", "ngo@example.com", "hash", "9000000001", "KA/1", 50);

    private Donation meal(int servings) {
        return new CookedMeal(donor, "Rice", Diet.VEG, servings, now, now.plus(Duration.ofHours(3)));
    }

    @Test
    void eachFoodTypeHasItsOwnSafeLimit() {
        Instant pickup = now.plus(Duration.ofHours(2));
        Instant printed = now.plus(Duration.ofDays(90));
        assertEquals(now.plus(Duration.ofHours(4)), meal(1).getSafeUntil());
        assertEquals(now.plus(Duration.ofHours(24)),
                new CookedMeal(donor, "Rice", Diet.VEG, 1, now, pickup, Storage.REFRIGERATED).getSafeUntil());
        assertEquals(now.plus(Duration.ofDays(3)),
                new FreshProduce(donor, "Fruit", Diet.VEGAN, 1, now, pickup).getSafeUntil());
        assertEquals(printed, new PackagedFood(donor, "Dal", Diet.VEGAN, 1, pickup, printed).getSafeUntil());
    }

    @Test
    void urgencyDependsOnFoodType() {
        Instant pickup = now.plus(Duration.ofHours(5));
        assertEquals(Urgency.LOW, new CookedMeal(donor, "Rice", Diet.VEG, 1, now, pickup).getUrgency(now));
        assertEquals(Urgency.HIGH, new FreshProduce(donor, "Fruit", Diet.VEGAN, 1, now, pickup).getUrgency(now));
    }

    @Test
    void organisationsNeedVerificationButPeopleDoNot() {
        assertTrue(donor.canTransact());
        assertFalse(ngo.canTransact());
        ngo.setVerified(true);
        assertTrue(ngo.canTransact());
        ngo.setActive(false);
        assertFalse(ngo.canTransact());
        assertEquals("asha@example.com", donor.getEmail());
    }

    @Test
    void servingsAreReservedCollectedAndReleased() {
        Donation donation = meal(10);
        FoodRequest first = new FoodRequest(donation, ngo, 6);
        FoodRequest second = new FoodRequest(donation, ngo, 6);
        first.accept("123456");
        assertEquals(4, donation.getAvailableServings());
        assertThrows(BusinessException.class, () -> second.accept("111111"));

        assertThrows(BusinessException.class, () -> first.collect("000000", now));
        first.collect("123456", now);
        assertEquals(6, donation.getCollectedServings());
        assertThrows(BusinessException.class, () -> first.closeAs(RequestStatus.CANCELLED));

        FoodRequest third = new FoodRequest(donation, ngo, 4);
        third.accept("222222");
        assertEquals(DonationStatus.FULLY_RESERVED, donation.getStatus());
        third.closeAs(RequestStatus.CANCELLED);
        assertEquals(DonationStatus.AVAILABLE, donation.getStatus());
        assertEquals(4, donation.getAvailableServings());
    }

    @Test
    void impactOverloadsAgree() {
        List<FoodRequest> requests = List.of(new FoodRequest(meal(10), ngo, 4), new FoodRequest(meal(10), ngo, 6));
        assertEquals(4.2, ImpactCalculator.foodKg(requests));
        assertEquals(ImpactCalculator.foodKg(10), ImpactCalculator.foodKg(requests));
    }
}
