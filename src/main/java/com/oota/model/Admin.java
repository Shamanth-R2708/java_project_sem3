package com.oota.model;

import jakarta.persistence.Entity;

@Entity
public class Admin extends User {
    protected Admin() { }

    public Admin(String name, String email, String passwordHash, String phone) {
        super(name, email, passwordHash, phone);
    }

    @Override
    public Role getRole() { return Role.ADMIN; }

    @Override
    public AccountType getAccountType() { return AccountType.ADMIN; }

    /** Admins run the platform; they neither give nor receive food. */
    @Override
    public boolean canTransact() { return false; }
}
