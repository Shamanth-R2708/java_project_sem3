package com.oota.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;

@Entity
public class IndividualRecipient extends Recipient {
    @Column(name = "people_served")
    private Integer householdSize;

    protected IndividualRecipient() { }

    public IndividualRecipient(String name, String email, String passwordHash, String phone, int householdSize) {
        super(name, email, passwordHash, phone);
        this.householdSize = householdSize;
    }

    @Override
    public AccountType getAccountType() { return AccountType.INDIVIDUAL_RECIPIENT; }

    @Override
    public int getPeopleServed() { return householdSize; }

    /** Two meals for each person at home. */
    @Override
    public int getMaxServingsPerRequest() { return householdSize * 2; }
}
