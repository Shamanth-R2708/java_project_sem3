package com.oota.model;

public enum RequestStatus {
    PENDING, ACCEPTED, DECLINED, COLLECTED, CANCELLED, EXPIRED;

    /** Open requests can still lead to a pickup. */
    public boolean isOpen() { return this == PENDING || this == ACCEPTED; }
}
