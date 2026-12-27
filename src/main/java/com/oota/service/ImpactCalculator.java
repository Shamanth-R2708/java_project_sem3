package com.oota.service;

import com.oota.model.FoodRequest;
import java.util.Collection;

/**
 * Turns servings into estimates of food and emissions saved.
 * METHOD OVERLOADING: foodKg accepts either a number of servings or a set of requests.
 */
public final class ImpactCalculator {
    /** Average meal weight, from WRAP (UK). */
    public static final double KG_PER_SERVING = 0.42;
    /** FAO Food Wastage Footprint: 3.3 Gt CO2e for 1.3 Gt of food wasted. */
    public static final double CO2_PER_KG = 2.5;

    private ImpactCalculator() { }

    public static double foodKg(int servings) { return round(servings * KG_PER_SERVING); }

    public static double foodKg(Collection<FoodRequest> requests) { return foodKg(servings(requests)); }

    public static double co2Kg(int servings) { return round(servings * KG_PER_SERVING * CO2_PER_KG); }

    public static int servings(Collection<FoodRequest> requests) {
        return requests.stream().mapToInt(FoodRequest::getServings).sum();
    }

    private static double round(double value) { return Math.round(value * 10) / 10.0; }
}
