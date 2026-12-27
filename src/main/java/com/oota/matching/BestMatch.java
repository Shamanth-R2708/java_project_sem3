package com.oota.matching;

import com.oota.model.Donation;
import com.oota.model.Recipient;
import com.oota.model.Urgency;
import java.time.Instant;
import org.springframework.stereotype.Component;

/** Combines distance, how well the quantity fits, and urgency. */
@Component
public class BestMatch implements MatchingStrategy {
    @Override
    public String getKey() { return "best"; }

    @Override
    public double score(Donation donation, Recipient recipient, Instant now) {
        double score = 0;
        if (donation.getCity().equalsIgnoreCase(recipient.getCity())) {
            score += 50;
            if (donation.getArea().equalsIgnoreCase(recipient.getArea())) score += 20;
        }
        // Up to 20 points when the listing covers everyone the recipient feeds.
        score += 20 * Math.min(1.0, (double) donation.getAvailableServings() / recipient.getPeopleServed());
        Urgency urgency = donation.getUrgency(now);
        if (urgency == Urgency.HIGH) score += 10;
        else if (urgency == Urgency.MEDIUM) score += 5;
        return score;
    }
}
