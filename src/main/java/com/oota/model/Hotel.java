package com.oota.model;

import jakarta.persistence.Entity;

@Entity
public class Hotel extends FoodBusiness {
    protected Hotel() { }

    public Hotel(String name, String email, String passwordHash, String phone, String fssaiLicence) {
        super(name, email, passwordHash, phone, fssaiLicence);
    }

    @Override
    public AccountType getAccountType() { return AccountType.HOTEL; }

    @Override
    public int getMaxServingsPerDonation() { return 2000; }
}
