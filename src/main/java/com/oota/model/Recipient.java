package com.oota.model;

import jakarta.persistence.Entity;

/** INHERITANCE: User -> Recipient. Anyone who receives food. */
@Entity
public abstract class Recipient extends User {
    protected Recipient() { }

    protected Recipient(String name, String email, String passwordHash, String phone) {
        super(name, email, passwordHash, phone);
    }

    @Override
    public Role getRole() { return Role.RECIPIENT; }

    /** Most servings this recipient can ask for at once, based on the people they feed. */
    public abstract int getMaxServingsPerRequest();

    /** How many people this recipient feeds. */
    public abstract int getPeopleServed();
}
