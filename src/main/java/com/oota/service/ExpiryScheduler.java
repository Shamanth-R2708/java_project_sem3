package com.oota.service;

import java.time.Instant;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** Closes listings that have passed their pickup deadline, once a minute. */
@Component
public class ExpiryScheduler {
    private final DonationService donations;

    public ExpiryScheduler(DonationService donations) { this.donations = donations; }

    @Scheduled(initialDelay = 5_000, fixedDelay = 60_000)
    public void closeOverdueListings() { donations.expireOverdue(Instant.now()); }
}
