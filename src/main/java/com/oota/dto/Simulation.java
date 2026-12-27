package com.oota.dto;

import com.oota.model.DonationStatus;
import java.time.Instant;
import java.util.List;

/** The guided simulation: a list of steps, each a complete picture of what every account sees. */
public record Simulation(List<Step> steps) {
    /** The four accounts on screen. */
    public enum Part { HOTEL, NGO, FAMILY, ADMIN }

    public enum Tone { PLAIN, GOOD, WAIT, REFUSED }

    /** What one account's page shows. `action` is the button being pressed, if any. */
    public record Screen(String heading, String detail, String action, String code, Tone tone) { }

    public record Alert(String text, boolean fresh) { }

    public record Panel(Part part, String name, String role, String badge, Tone badgeTone, Screen screen,
                        List<Alert> alerts) { }

    public record Food(String title, int total, int available, int reserved, int collected, DonationStatus status,
                       Instant pickupBy, Instant safeUntil) { }

    public record Step(String chapter, String title, String text, String concept, String code, Instant time,
                       Part actor, List<Part> notified, boolean refused, Food food, List<Panel> panels) { }
}
