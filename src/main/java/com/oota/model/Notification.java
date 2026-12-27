package com.oota.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "notifications")
public class Notification {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private User recipient;

    @Column(nullable = false, length = 400)
    private String message;

    /** The listing this is about, if any. */
    private Long donationId;

    @Column(name = "is_read", nullable = false)
    private boolean read;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    protected Notification() { }

    public Notification(User recipient, String message, Long donationId) {
        this.recipient = recipient;
        this.message = message;
        this.donationId = donationId;
    }

    public Long getId() { return id; }
    public String getMessage() { return message; }
    public Long getDonationId() { return donationId; }
    public boolean isRead() { return read; }
    public Instant getCreatedAt() { return createdAt; }
}
