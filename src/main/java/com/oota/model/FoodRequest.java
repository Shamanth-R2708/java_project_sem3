package com.oota.model;

import com.oota.service.BusinessException;
import jakarta.persistence.*;
import java.time.Instant;

/** A recipient asking for some servings of a donation, from request to handover. */
@Entity
@Table(name = "food_requests")
public class FoodRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Donation donation;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Recipient recipient;

    @Column(nullable = false)
    private int servings;

    @Column(length = 300)
    private String message;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RequestStatus status = RequestStatus.PENDING;

    private String pickupCode;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    private Instant collectedAt;
    private Integer rating;

    @Column(length = 300)
    private String feedback;

    @Version
    private long version;

    protected FoodRequest() { }

    public FoodRequest(Donation donation, Recipient recipient, int servings) {
        this(donation, recipient, servings, null);
    }

    /** CONSTRUCTOR OVERLOADING: the message is optional. */
    public FoodRequest(Donation donation, Recipient recipient, int servings, String message) {
        this.donation = donation;
        this.recipient = recipient;
        this.servings = servings;
        this.message = message;
    }

    public void accept(String pickupCode) {
        require(RequestStatus.PENDING, "This request has already been answered.");
        donation.reserve(servings);
        this.pickupCode = pickupCode;
        status = RequestStatus.ACCEPTED;
    }

    public void decline() {
        require(RequestStatus.PENDING, "This request has already been answered.");
        status = RequestStatus.DECLINED;
    }

    public void collect(String code, Instant now) {
        require(RequestStatus.ACCEPTED, "Only accepted requests can be collected.");
        if (!pickupCode.equals(code)) {
            throw new BusinessException("That code doesn't match. Ask the recipient to read it again.");
        }
        donation.recordCollection(servings);
        collectedAt = now;
        status = RequestStatus.COLLECTED;
    }

    /** Ends an open request early. Reserved servings go back to the listing. */
    public void closeAs(RequestStatus closedStatus) {
        if (!status.isOpen()) throw new BusinessException("This request is already closed.");
        if (status == RequestStatus.ACCEPTED) donation.release(servings);
        status = closedStatus;
    }

    public void rate(int rating, String feedback) {
        require(RequestStatus.COLLECTED, "You can rate a donation after collecting it.");
        if (this.rating != null) throw new BusinessException("You have already rated this donation.");
        this.rating = rating;
        this.feedback = feedback;
    }

    private void require(RequestStatus expected, String message) {
        if (status != expected) throw new BusinessException(message);
    }

    public Long getId() { return id; }
    public Donation getDonation() { return donation; }
    public Recipient getRecipient() { return recipient; }
    public int getServings() { return servings; }
    public String getMessage() { return message; }
    public RequestStatus getStatus() { return status; }
    public String getPickupCode() { return pickupCode; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getCollectedAt() { return collectedAt; }
    public Integer getRating() { return rating; }
    public String getFeedback() { return feedback; }
}
