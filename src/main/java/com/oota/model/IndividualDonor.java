package com.oota.model;

import jakarta.persistence.Entity;

@Entity
public class IndividualDonor extends Donor {
    protected IndividualDonor() { }

    public IndividualDonor(String name, String email, String passwordHash, String phone) {
        super(name, email, passwordHash, phone);
    }

    @Override
    public AccountType getAccountType() { return AccountType.INDIVIDUAL_DONOR; }

    @Override
    public int getMaxServingsPerDonation() { return 100; }
}
