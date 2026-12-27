package com.oota.service;

import com.oota.dto.Inputs.NewDonation;
import com.oota.dto.Inputs.Register;
import com.oota.dto.Simulation;
import com.oota.dto.Simulation.*;
import com.oota.model.*;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Plays one afternoon on Oota using the real domain classes: the same factories, safety limits, serving counts and
 * pickup code checks as the live app. Refusals come from the real rules too. Nothing is saved to the database.
 */
class SimulationStory {
    private static final String CODE = "482915";
    private static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH);

    private final ZoneId zone;
    private final LocalDate today;
    private final List<Step> steps = new ArrayList<>();
    private final Map<Part, Screen> screens = new EnumMap<>(Part.class);
    private final Map<Part, List<String>> alerts = new EnumMap<>(Part.class);
    private final Set<Part> notified = EnumSet.noneOf(Part.class);

    private final Donor hotel;
    private final Recipient ngo;
    private final Recipient family;
    private Donation donation;
    private FoodRequest ngoRequest;
    private FoodRequest familyRequest;
    private String chapter;
    private Instant now;

    SimulationStory(ZoneId zone) {
        this.zone = zone;
        this.today = LocalDate.now(zone);
        hotel = (Donor) account(AccountType.HOTEL, "Hotel Kaveri Residency", "Kengeri", "10000000000002", null);
        ngo = (Recipient) account(AccountType.NGO, "Akshara Shelter Trust", "Rajarajeshwari Nagar", "KA/2019/0231445", 120);
        family = (Recipient) account(AccountType.INDIVIDUAL_RECIPIENT, "Ramesh Kumar", "Kengeri", null, 5);
        ((Verifiable) hotel).setVerified(true);
        for (Part part : Part.values()) alerts.put(part, new ArrayList<>());
    }

    private static User account(AccountType type, String name, String area, String registration, Integer people) {
        return UserFactory.create(new Register(type, name, type + "@simulation.local", "unused", "9000000000",
                "2, Main Road", area, "Bengaluru", registration, people), "unused");
    }

    Simulation play() {
        joining();
        listing();
        requesting();
        handover();
        closing();
        return new Simulation(List.copyOf(steps));
    }

    private void joining() {
        chapter = "Joining";
        at(12, 30);
        show(Part.HOTEL, "Your donations", "Nothing listed yet.", null, Tone.PLAIN);
        show(Part.NGO, "Create an account", "Akshara Shelter Trust feeds 120 people a day.", null, Tone.PLAIN);
        show(Part.FAMILY, "Find food", "A household of 5, looking for meals nearby.", null, Tone.PLAIN);
        show(Part.ADMIN, "Overview", "No organisations to verify.", null, Tone.PLAIN);
        step("Four accounts, one afternoon",
                "A hotel has food to spare. A shelter and a family need it. An admin keeps the platform trustworthy. "
                        + "Watch all four at once.",
                "Inheritance", "Hotel → FoodBusiness → Donor → User\nNgo → Recipient → User", null, false);

        at(12, 35);
        show(Part.NGO, "Waiting for verification", "You can look around, but you can't request food yet.", "Create account", Tone.WAIT);
        show(Part.ADMIN, "1 organisation to verify", "Akshara Shelter Trust, KA/2019/0231445", null, Tone.WAIT);
        step("The shelter signs up, and has to wait",
                "NGOs, restaurants and hotels must be checked by an admin first, so nobody can pose as a charity to "
                        + "collect food. Families and individual donors can start straight away.",
                "Method overriding", "ngo.canTransact()  → " + ngo.canTransact()
                        + "\nfamily.canTransact()  → " + family.canTransact(), Part.NGO, false);

        at(12, 40);
        ((Verifiable) ngo).setVerified(true);
        show(Part.ADMIN, "Everyone has been reviewed", "Akshara Shelter Trust is verified.", "Verify", Tone.GOOD);
        show(Part.NGO, "Find food", "Verified. Ready to request food.", null, Tone.GOOD);
        alert(Part.NGO, "Your organisation is verified. You can start now.");
        step("The admin verifies the shelter",
                "The admin compares the registration number and approves it. The shelter is alerted at once.",
                "Abstraction", "organisation.setVerified(true)\nngo.canTransact()  → " + ngo.canTransact(), Part.ADMIN, false);
    }

    private void listing() {
        chapter = "Listing food";
        at(13, 5);
        String refusal = refused(() -> DonationFactory.create(hotel, meal("Breakfast upma", 40, time(8, 0), time(14, 0)), now));
        show(Part.HOTEL, "List food: Breakfast upma", refusal, "List this food", Tone.REFUSED);
        step("Unsafe food is refused",
                "The hotel tries to list upma cooked at 8 am. Cooked food at room temperature is allowed 4 hours, "
                        + "so the app won't accept it.",
                "Polymorphism", "donation.getSafeUntil()  → " + clock(time(8, 0).plus(Duration.ofHours(4)))
                        + "\nBusinessException: can't be listed", Part.HOTEL, true);

        at(13, 10);
        donation = DonationFactory.create(hotel, meal("Vegetable pulao and raita", 100, time(13, 0), time(16, 30)), now);
        show(Part.HOTEL, "Vegetable pulao and raita", "100 servings listed. Pick up by 4:30 pm.", "List this food", Tone.GOOD);
        step("Fresh lunch is listed",
                "100 servings, cooked at 1 pm. The app works out that they are safe until "
                        + clock(donation.getSafeUntil()) + ". Each block of the tiffin is 10 servings.",
                "Polymorphism", "new CookedMeal(...)\ndonation.getSafeUntil()  → " + clock(donation.getSafeUntil()),
                Part.HOTEL, false);

        String listed = hotel.getName() + " listed 100 servings of " + donation.getTitle() + " in " + donation.getArea() + ".";
        alert(Part.NGO, listed);
        alert(Part.FAMILY, listed);
        show(Part.NGO, "New: Vegetable pulao and raita", "100 servings in Kengeri. Exact address is hidden for now.", null, Tone.PLAIN);
        show(Part.FAMILY, "New: Vegetable pulao and raita", "100 servings in Kengeri. Exact address is hidden for now.", null, Tone.PLAIN);
        step("Everyone nearby is alerted",
                "One listing sends an alert to every eligible recipient in the city. No phone calls and no message groups.",
                "Method overloading", "notifications.send(nearby, message, donation)", Part.HOTEL, false);
    }

    private void requesting() {
        chapter = "Requests";
        at(13, 20);
        ngoRequest = new FoodRequest(donation, ngo, 70);
        show(Part.NGO, "Request sent", "70 servings. Waiting for the donor.", "Send request", Tone.WAIT);
        show(Part.HOTEL, "1 request to answer", "Akshara Shelter Trust wants 70 servings.", null, Tone.WAIT);
        alert(Part.HOTEL, ngo.getName() + " asked for 70 servings of " + donation.getTitle() + ".");
        step("The shelter asks for 70 servings",
                "The shelter feeds 120 people, so it can ask for up to 120 servings. Nothing is reserved until the hotel agrees.",
                "Constructors", "new FoodRequest(donation, ngo, 70)\nngo.getMaxServingsPerRequest()  → "
                        + ngo.getMaxServingsPerRequest(), Part.NGO, false);

        at(13, 24);
        familyRequest = new FoodRequest(donation, family, 10);
        show(Part.FAMILY, "Request sent", "10 servings. Waiting for the donor.", "Send request", Tone.WAIT);
        show(Part.HOTEL, "2 requests to answer", "The shelter wants 70 servings, the family wants 10.", null, Tone.WAIT);
        alert(Part.HOTEL, family.getName() + " asked for 10 servings of " + donation.getTitle() + ".");
        step("The family asks for 10",
                "A household can ask for two meals per person. Limits like this keep the sharing fair.",
                "Method overriding", "family.getMaxServingsPerRequest()  → " + family.getMaxServingsPerRequest(),
                Part.FAMILY, false);

        at(13, 30);
        ngoRequest.accept(CODE);
        show(Part.HOTEL, "Accepted: 70 servings", "1 request still to answer.", "Accept", Tone.GOOD);
        ticket(Part.NGO, "70 servings are yours", CODE);
        alert(Part.NGO, hotel.getName() + " accepted your request for " + donation.getTitle() + ". Your pickup code is ready.");
        step("The hotel accepts the shelter",
                "70 servings are reserved. Only now does the shelter see the address and a private pickup code.",
                "Encapsulation", "request.accept(code)\ndonation.reserve(70)  → " + donation.getAvailableServings() + " left",
                Part.HOTEL, false);

        at(13, 32);
        String familyCode = "730264";
        familyRequest.accept(familyCode);
        show(Part.HOTEL, "Accepted: 10 servings", "Two pickups to come.", "Accept", Tone.GOOD);
        ticket(Part.FAMILY, "10 servings are yours", familyCode);
        alert(Part.FAMILY, hotel.getName() + " accepted your request for " + donation.getTitle() + ". Your pickup code is ready.");
        step("The hotel accepts the family",
                "Every recipient gets a different code. " + donation.getAvailableServings() + " servings are still open to others.",
                "Encapsulation", "donation.reserve(10)  → " + donation.getAvailableServings() + " left", Part.HOTEL, false);
    }

    private void handover() {
        chapter = "Handover";
        at(14, 15);
        String refusal = refused(() -> ngoRequest.collect("111111", now));
        show(Part.HOTEL, "Enter the pickup code: 111111", refusal, "Hand over", Tone.REFUSED);
        step("A wrong code is refused",
                "Someone arrives claiming to be from the shelter, but with the wrong code. The food stays where it is.",
                "Encapsulation", "request.collect(\"111111\")\nBusinessException: code doesn't match", Part.HOTEL, true);

        at(14, 20);
        ngoRequest.collect(CODE, now);
        show(Part.HOTEL, "Handed over: 70 servings", "1 pickup to come.", "Hand over", Tone.GOOD);
        show(Part.NGO, "Collected", "70 servings are on their way to the shelter.", null, Tone.GOOD);
        alert(Part.NGO, "You collected 70 servings of " + donation.getTitle() + ". How was it?");
        step("The right code releases the food",
                "The shelter's driver reads out " + CODE.substring(0, 3) + " " + CODE.substring(3)
                        + ". The hotel enters it, and 70 meals are counted.",
                "Encapsulation", "request.collect(\"" + CODE + "\")  → " + ngoRequest.getStatus(), Part.HOTEL, false);

        at(14, 45);
        familyRequest.collect("730264", now);
        show(Part.HOTEL, "Handed over: 10 servings", "All pickups are done.", "Hand over", Tone.GOOD);
        show(Part.FAMILY, "Collected", "10 servings are home for lunch and dinner.", null, Tone.GOOD);
        alert(Part.FAMILY, "You collected 10 servings of " + donation.getTitle() + ". How was it?");
        step("The family collects theirs",
                "Same check, different code. " + donation.getCollectedServings() + " of the 100 servings have now reached people.",
                "Classes and objects", "donation.getCollectedServings()  → " + donation.getCollectedServings(), Part.HOTEL, false);

        at(15, 10);
        FoodRequest second = new FoodRequest(donation, ngo, 20);
        second.accept("619038");
        int held = donation.getAvailableServings();
        second.closeAs(RequestStatus.CANCELLED);
        show(Part.NGO, "Second request cancelled", "The van can't make another trip today.", "Cancel request", Tone.WAIT);
        show(Part.HOTEL, "A request was cancelled", "20 servings are open again.", null, Tone.PLAIN);
        alert(Part.HOTEL, ngo.getName() + " cancelled their request for " + donation.getTitle() + ".");
        step("Plans change, and nothing gets stuck",
                "The shelter had reserved the last 20 as well, but has to cancel. The servings go straight back to the "
                        + "listing for someone else.",
                "Encapsulation", "available before: " + held + "\ndonation.release(20)  → " + donation.getAvailableServings() + " left",
                Part.NGO, false);
    }

    private void closing() {
        chapter = "Closing";
        at(15, 30);
        ngoRequest.rate(5, "Hot, fresh and well packed.");
        show(Part.NGO, "Thanks for rating", "5 out of 5: “Hot, fresh and well packed.”", "Send", Tone.GOOD);
        show(Part.HOTEL, "Rated 5 out of 5", "“Hot, fresh and well packed.”", null, Tone.GOOD);
        alert(Part.HOTEL, ngo.getName() + " rated " + donation.getTitle() + " 5 out of 5.");
        step("The shelter rates the food",
                "Ratings appear on the hotel's future listings, so good donors earn trust.",
                "Encapsulation", "request.rate(5, feedback)\nrequest.getRating()  → " + ngoRequest.getRating(), Part.NGO, false);

        at(16, 30);
        int left = donation.getAvailableServings();
        donation.close();
        show(Part.HOTEL, "Listing closed", donation.getCollectedServings() + " of 100 servings were collected.", null, Tone.PLAIN);
        alert(Part.HOTEL, "Your listing " + donation.getTitle() + " reached its deadline. "
                + donation.getCollectedServings() + " of 100 servings were collected.");
        step("The deadline closes the listing",
                "At 4:30 pm the app closes it by itself, so nobody can collect food that may no longer be safe. "
                        + left + " servings went unclaimed.",
                "Encapsulation", "donation.close()\ndonation.getStatus()  → " + donation.getStatus(), null, false);

        int fed = donation.getCollectedServings();
        double kg = ImpactCalculator.foodKg(fed);
        show(Part.ADMIN, fed + " servings shared today", "About " + Math.round(kg) + " kg of food and "
                + Math.round(ImpactCalculator.co2Kg(fed)) + " kg of CO₂e saved.", null, Tone.GOOD);
        show(Part.HOTEL, "Your impact: " + fed + " servings", "Good food, not thrown away.", null, Tone.GOOD);
        show(Part.NGO, "70 people fed", "One verified shelter, one trip.", null, Tone.GOOD);
        show(Part.FAMILY, "Dinner is sorted", "Two meals each for five people.", null, Tone.GOOD);
        step(fed + " meals reached people instead of the bin",
                "That is Sustainable Development Goal 2, Zero Hunger, in one afternoon with one hotel.",
                "Method overloading", "ImpactCalculator.foodKg(" + fed + ")  → " + kg + " kg", null, false);
    }

    // ---- Helpers ----

    private NewDonation meal(String title, int servings, Instant cookedAt, Instant pickupBy) {
        return new NewDonation(FoodType.COOKED, title, null, Diet.VEG, "Milk", servings, Storage.ROOM_TEMPERATURE,
                cookedAt, null, pickupBy, "2, Mysore Road", "Kengeri", "Bengaluru");
    }

    private Instant time(int hour, int minute) { return today.atTime(LocalTime.of(hour, minute)).atZone(zone).toInstant(); }

    private void at(int hour, int minute) { now = time(hour, minute); }

    private String clock(Instant time) { return CLOCK.format(time.atZone(zone)).toLowerCase(Locale.ENGLISH); }

    private void show(Part part, String heading, String detail, String action, Tone tone) {
        screens.put(part, new Screen(heading, detail, action, null, tone));
    }

    private void ticket(Part part, String heading, String code) {
        screens.put(part, new Screen(heading, donation.getPickupAddress() + ", " + donation.getArea(), null, code, Tone.GOOD));
    }

    private void alert(Part part, String text) {
        alerts.get(part).add(0, text);
        notified.add(part);
    }

    /** Runs something the rules must refuse, and returns the message a user would see. */
    private static String refused(Runnable action) {
        try {
            action.run();
        } catch (BusinessException e) {
            return e.getMessage();
        }
        throw new IllegalStateException("The simulation expected this to be refused");
    }

    /** Records the current state of everything, then clears what applies to one step only. */
    private void step(String title, String text, String concept, String code, Part actor, boolean refused) {
        Food food = donation == null ? null : new Food(donation.getTitle(), donation.getTotalServings(),
                donation.getAvailableServings(),
                donation.getTotalServings() - donation.getAvailableServings() - donation.getCollectedServings(),
                donation.getCollectedServings(), donation.getStatus(), donation.getPickupBy(), donation.getSafeUntil());
        List<Panel> panels = List.of(panel(Part.HOTEL, hotel, "Hotel"), panel(Part.NGO, ngo, "NGO"),
                panel(Part.FAMILY, family, "Family"), panel(Part.ADMIN, null, "Admin"));
        steps.add(new Step(chapter, title, text, concept, code, now, actor, List.copyOf(notified), refused, food, panels));
        notified.clear();
        // A pressed button belongs to the step it was pressed in.
        screens.replaceAll((part, s) -> new Screen(s.heading(), s.detail(), null, s.code(), s.tone()));
    }

    private Panel panel(Part part, User user, String role) {
        String badge = "Runs the platform";
        Tone tone = Tone.PLAIN;
        if (user instanceof Verifiable v) {
            badge = v.isVerified() ? "Verified" : steps.isEmpty() ? "New" : "Awaiting review";
            tone = v.isVerified() ? Tone.GOOD : Tone.WAIT;
        } else if (user != null) {
            badge = "No check needed";
        }
        List<String> texts = alerts.get(part);
        List<Alert> shown = new ArrayList<>();
        for (int i = 0; i < texts.size(); i++) shown.add(new Alert(texts.get(i), i == 0 && notified.contains(part)));
        return new Panel(part, user == null ? "Oota Admin" : user.getName(), role, badge, tone, screens.get(part), shown);
    }
}
