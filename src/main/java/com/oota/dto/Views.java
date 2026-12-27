package com.oota.dto;

import com.oota.model.*;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

/**
 * What the API returns. Entities are never sent directly, so password hashes, private
 * addresses and pickup codes cannot leak by accident.
 */
public final class Views {
    private Views() { }

    public record UserView(Long id, String name, String email, String phone, String address, String area, String city,
                           Role role, AccountType accountType, String accountLabel, boolean active, boolean canTransact,
                           Boolean verified, String registrationLabel, String registrationNumber,
                           Integer maxServings, Integer peopleServed, Instant createdAt) {
        public static UserView of(User user) {
            Verifiable organisation = user instanceof Verifiable v ? v : null;
            Integer max = user instanceof Donor d ? Integer.valueOf(d.getMaxServingsPerDonation())
                    : user instanceof Recipient r ? Integer.valueOf(r.getMaxServingsPerRequest()) : null;
            return new UserView(user.getId(), user.getName(), user.getEmail(), user.getPhone(), user.getAddress(),
                    user.getArea(), user.getCity(), user.getRole(), user.getAccountType(),
                    user.getAccountType().getLabel(), user.isActive(), user.canTransact(),
                    organisation == null ? null : organisation.isVerified(),
                    organisation == null ? null : organisation.getRegistrationLabel(),
                    organisation == null ? null : organisation.getRegistrationNumber(),
                    max, user instanceof Recipient r ? r.getPeopleServed() : null, user.getCreatedAt());
        }
    }

    public record DonationView(Long id, String title, String description, FoodType foodType, Diet diet,
                               String allergens, Storage storage, int totalServings, int availableServings,
                               int collectedServings, Instant preparedAt, Instant pickupBy, Instant safeUntil,
                               Urgency urgency, String handlingAdvice, String area, String city,
                               String pickupAddress, String donorName, String donorType, Double donorRating,
                               DonationStatus status, Instant createdAt) {

        /** METHOD OVERLOADING: the short form hides the exact address. */
        public static DonationView of(Donation donation) { return of(donation, false, null); }

        public static DonationView of(Donation donation, boolean showAddress, Double donorRating) {
            return build(donation, donation.getDonor().getName(), showAddress, donorRating);
        }

        /** For visitors who are not signed in: individual donors stay anonymous. */
        public static DonationView anonymous(Donation donation) {
            Donor donor = donation.getDonor();
            String name = donor instanceof FoodBusiness ? donor.getName() : donor.getAccountType().getLabel();
            return build(donation, name, false, null);
        }

        private static DonationView build(Donation d, String donorName, boolean showAddress, Double rating) {
            return new DonationView(d.getId(), d.getTitle(), d.getDescription(), d.getFoodType(), d.getDiet(),
                    d.getAllergens(), d instanceof CookedMeal meal ? meal.getStorage() : null, d.getTotalServings(),
                    d.getAvailableServings(), d.getCollectedServings(), d.getPreparedAt(), d.getPickupBy(),
                    d.getSafeUntil(), d.getUrgency(Instant.now()), d.getHandlingAdvice(), d.getArea(), d.getCity(),
                    showAddress ? d.getPickupAddress() : null, donorName, d.getDonor().getAccountType().getLabel(),
                    rating, d.getStatus(), d.getCreatedAt());
        }
    }

    public record RequestView(Long id, Long donationId, String donationTitle, Instant pickupBy, int servings,
                              String message, RequestStatus status, String pickupCode, String otherName,
                              String otherType, String otherPhone, Integer peopleServed, String pickupAddress,
                              Instant createdAt, Instant collectedAt, Integer rating, String feedback) {

        /** For the recipient: shows the code, and the donor's contact details once accepted. */
        public static RequestView forRecipient(FoodRequest r) {
            Donation d = r.getDonation();
            boolean accepted = r.getStatus() == RequestStatus.ACCEPTED;
            String address = d.getPickupAddress() + ", " + d.getArea() + ", " + d.getCity();
            return new RequestView(r.getId(), d.getId(), d.getTitle(), d.getPickupBy(), r.getServings(),
                    r.getMessage(), r.getStatus(), accepted ? r.getPickupCode() : null, d.getDonor().getName(),
                    d.getDonor().getAccountType().getLabel(), accepted ? d.getDonor().getPhone() : null, null,
                    accepted ? address : null, r.getCreatedAt(), r.getCollectedAt(), r.getRating(), r.getFeedback());
        }

        /** For the donor: never includes the code, because the recipient must bring it. */
        public static RequestView forDonor(FoodRequest r) {
            Donation d = r.getDonation();
            Recipient who = r.getRecipient();
            boolean accepted = r.getStatus() == RequestStatus.ACCEPTED;
            return new RequestView(r.getId(), d.getId(), d.getTitle(), d.getPickupBy(), r.getServings(),
                    r.getMessage(), r.getStatus(), null, who.getName(), who.getAccountType().getLabel(),
                    accepted ? who.getPhone() : null, who.getPeopleServed(), null, r.getCreatedAt(),
                    r.getCollectedAt(), r.getRating(), r.getFeedback());
        }
    }

    public record NotificationView(Long id, String message, Long donationId, boolean read, Instant createdAt) {
        public static NotificationView of(Notification n) {
            return new NotificationView(n.getId(), n.getMessage(), n.getDonationId(), n.isRead(), n.getCreatedAt());
        }
    }

    public record Notifications(long unread, List<NotificationView> items) { }

    public record Session(UserView user, long unread, boolean demo) { }

    public record Day(LocalDate date, int servings) { }

    public record Impact(int servings, int pickups, double foodKg, double co2Kg, List<Day> daily) { }

    public record PublicStats(Impact impact, long donors, long recipients, int availableNow, boolean demo) { }

    public record AdminSummary(Impact impact, long donors, long recipients, long openListings, long awaitingReview) { }
}
