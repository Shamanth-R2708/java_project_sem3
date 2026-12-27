package com.oota.model;

import jakarta.persistence.Entity;

@Entity
public class Restaurant extends FoodBusiness {
    protected Restaurant() { }

    public Restaurant(String name, String email, String passwordHash, String phone, String fssaiLicence) {
        super(name, email, passwordHash, phone, fssaiLicence);
    }

    @Override
    public AccountType getAccountType() { return AccountType.RESTAURANT; }

    @Override
    public int getMaxServingsPerDonation() { return 500; }
}
