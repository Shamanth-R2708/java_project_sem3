package com.oota.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;

/** INHERITANCE: User -> Donor -> FoodBusiness. A licensed kitchen, checked by an admin. */
@Entity
public abstract class FoodBusiness extends Donor implements Verifiable {
    @Column(name = "registration_number")
    private String registrationNumber;

    private Boolean verified = false;

    protected FoodBusiness() { }

    protected FoodBusiness(String name, String email, String passwordHash, String phone, String fssaiLicence) {
        super(name, email, passwordHash, phone);
        this.registrationNumber = fssaiLicence;
    }

    @Override
    public boolean canTransact() { return super.canTransact() && isVerified(); }

    @Override
    public boolean isVerified() { return Boolean.TRUE.equals(verified); }

    @Override
    public void setVerified(boolean verified) { this.verified = verified; }

    @Override
    public String getRegistrationNumber() { return registrationNumber; }

    @Override
    public String getRegistrationLabel() { return "FSSAI licence"; }
}
