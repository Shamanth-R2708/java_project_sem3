package com.oota.matching;

import com.oota.model.Donation;
import com.oota.model.Recipient;
import java.time.Instant;

/**
 * ABSTRACTION and POLYMORPHISM: one way of ranking listings for a recipient.
 * To add a new sort order, add a class; nothing that uses strategies has to change.
 */
public interface MatchingStrategy {
    /** The name used by the front end to choose this order. */
    String getKey();

    /** Listings with higher scores are shown first. */
    double score(Donation donation, Recipient recipient, Instant now);
}
