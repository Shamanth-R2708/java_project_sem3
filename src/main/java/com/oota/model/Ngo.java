package com.oota.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;

@Entity
public class Ngo extends Recipient implements Verifiable {
    @Column(name = "registration_number")
    private String registrationNumber;

    @Column(name = "people_served")
    private Integer peopleServed;

    private Boolean verified = false;

    protected Ngo() { }

    public Ngo(String name, String email, String passwordHash, String phone,
               String registrationNumber, int peopleServed) {
        super(name, email, passwordHash, phone);
        this.registrationNumber = registrationNumber;
        this.peopleServed = peopleServed;
    }

    @Override
    public AccountType getAccountType() { return AccountType.NGO; }

    @Override
    public int getPeopleServed() { return peopleServed; }

    /** An NGO can collect one meal for each person it feeds. */
    @Override
    public int getMaxServingsPerRequest() { return peopleServed; }

    @Override
    public boolean canTransact() { return super.canTransact() && isVerified(); }

    @Override
    public boolean isVerified() { return Boolean.TRUE.equals(verified); }

    @Override
    public void setVerified(boolean verified) { this.verified = verified; }

    @Override
    public String getRegistrationNumber() { return registrationNumber; }

    @Override
    public String getRegistrationLabel() { return "NGO registration"; }
}
