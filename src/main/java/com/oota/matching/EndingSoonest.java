package com.oota.matching;

import com.oota.model.Donation;
import com.oota.model.Recipient;
import java.time.Instant;
import org.springframework.stereotype.Component;

@Component
public class EndingSoonest implements MatchingStrategy {
    @Override
    public String getKey() { return "soonest"; }

    @Override
    public double score(Donation donation, Recipient recipient, Instant now) {
        return -donation.getPickupBy().getEpochSecond();
    }
}
