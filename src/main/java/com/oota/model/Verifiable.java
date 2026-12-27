package com.oota.model;

/**
 * ABSTRACTION through an interface: organisations that an admin must check
 * before they can use the platform. Individuals do not implement it.
 */
public interface Verifiable {
    boolean isVerified();

    void setVerified(boolean verified);

    /** The licence or registration number that the admin checks. */
    String getRegistrationNumber();

    String getRegistrationLabel();
}
