package com.oota.model;

/** The kind of account chosen at registration. Each value maps to one User subclass. */
public enum AccountType {
    RESTAURANT("Restaurant"),
    HOTEL("Hotel"),
    INDIVIDUAL_DONOR("Individual donor"),
    NGO("NGO"),
    INDIVIDUAL_RECIPIENT("Individual recipient"),
    ADMIN("Administrator");

    private final String label;

    AccountType(String label) { this.label = label; }

    public String getLabel() { return label; }
}
