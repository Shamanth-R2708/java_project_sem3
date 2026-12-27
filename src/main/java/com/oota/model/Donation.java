package com.oota.model;

import com.oota.service.BusinessException;
import jakarta.persistence.*;
import java.time.Duration;
import java.time.Instant;

/**
 * ABSTRACTION: a listing of surplus food. Subclasses decide how long their food stays safe,
 * how urgent it is and what handling advice to show.
 *
 * ENCAPSULATION: servings can only change through reserve(), release() and recordCollection(),
 * so the count can never go negative or above the total.
 */
@Entity
@Table(name = "donations")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "food_type", length = 40)
public abstract class Donation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Donor donor;

    @Column(nullable = false)
    private String title;

    @Column(length = 600)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Diet diet;

    private String allergens;

    @Column(nullable = false)
    private int totalServings;

    @Column(nullable = false)
    private int availableServings;

    @Column(nullable = false)
    private int collectedServings;

    /** When the food was cooked, packed or harvested. */
    @Column(nullable = false)
    private Instant preparedAt;

    @Column(nullable = false)
    private Instant pickupBy;

    @Column(nullable = false)
    private String pickupAddress;

    @Column(nullable = false)
    private String area;

    @Column(nullable = false)
    private String city;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DonationStatus status = DonationStatus.AVAILABLE;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    /** Optimistic lock: two simultaneous changes to one listing cannot both succeed. */
    @Version
    private long version;

    protected Donation() { }

    protected Donation(Donor donor, String title, Diet diet, int servings, Instant preparedAt, Instant pickupBy) {
        this.donor = donor;
        this.title = title.trim();
        this.diet = diet;
        this.totalServings = servings;
        this.availableServings = servings;
        this.preparedAt = preparedAt;
        this.pickupBy = pickupBy;
        setPickupLocation(donor.getAddress(), donor.getArea(), donor.getCity());
    }

    public abstract FoodType getFoodType();

    /** The latest moment this food can be handed over. */
    public abstract Instant getSafeUntil();

    public abstract String getHandlingAdvice();

    /** Listings with less time left than this are shown as urgent. */
    protected abstract Duration getUrgentWindow();

    /** Uses the subclass's own window: the same call gives different results for rice and for biscuits. */
    public Urgency getUrgency(Instant now) {
        Duration left = Duration.between(now, pickupBy);
        Duration urgent = getUrgentWindow();
        if (left.compareTo(urgent) <= 0) return Urgency.HIGH;
        return left.compareTo(urgent.multipliedBy(3)) <= 0 ? Urgency.MEDIUM : Urgency.LOW;
    }

    public boolean isOpenAt(Instant now) {
        return status == DonationStatus.AVAILABLE && availableServings > 0 && now.isBefore(pickupBy);
    }

    public void reserve(int servings) {
        if (servings <= 0) throw new BusinessException("Servings must be at least 1.");
        if (servings > availableServings) {
            throw new BusinessException("Only " + availableServings + " servings are left.");
        }
        availableServings -= servings;
        if (availableServings == 0) status = DonationStatus.FULLY_RESERVED;
    }

    public void release(int servings) {
        availableServings = Math.min(totalServings - collectedServings, availableServings + servings);
        if (status == DonationStatus.FULLY_RESERVED && availableServings > 0) status = DonationStatus.AVAILABLE;
    }

    /** Records the handover of servings that were reserved earlier. */
    public void recordCollection(int servings) {
        collectedServings += servings;
        if (collectedServings >= totalServings) status = DonationStatus.COMPLETED;
    }

    public void cancel() { status = DonationStatus.CANCELLED; }

    /** Closes the listing at its deadline. It counts as completed if any food was collected. */
    public void close() { status = collectedServings > 0 ? DonationStatus.COMPLETED : DonationStatus.EXPIRED; }

    public boolean isClosed() {
        return status != DonationStatus.AVAILABLE && status != DonationStatus.FULLY_RESERVED;
    }

    public final void setPickupLocation(String address, String area, String city) {
        this.pickupAddress = address;
        this.area = area;
        this.city = city;
    }

    public void setDetails(String description, String allergens) {
        this.description = description;
        this.allergens = allergens;
    }

    public Long getId() { return id; }
    public Donor getDonor() { return donor; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public Diet getDiet() { return diet; }
    public String getAllergens() { return allergens; }
    public int getTotalServings() { return totalServings; }
    public int getAvailableServings() { return availableServings; }
    public int getCollectedServings() { return collectedServings; }
    public Instant getPreparedAt() { return preparedAt; }
    public Instant getPickupBy() { return pickupBy; }
    public String getPickupAddress() { return pickupAddress; }
    public String getArea() { return area; }
    public String getCity() { return city; }
    public DonationStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
}
