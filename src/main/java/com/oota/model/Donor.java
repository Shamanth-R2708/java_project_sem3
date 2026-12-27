package com.oota.model;

import jakarta.persistence.Entity;

/** INHERITANCE: User -> Donor. Anyone who gives food. */
@Entity
public abstract class Donor extends User {
    protected Donor() { }

    protected Donor(String name, String email, String passwordHash, String phone) {
        super(name, email, passwordHash, phone);
    }

    @Override
    public Role getRole() { return Role.DONOR; }

    /** Largest single listing this kind of donor can post. */
    public abstract int getMaxServingsPerDonation();
}
