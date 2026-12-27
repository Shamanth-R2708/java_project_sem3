package com.oota.config;

import com.oota.model.*;
import com.oota.repository.*;
import com.oota.service.BusinessException;
import com.oota.service.LoginAttempts;
import com.oota.service.NotificationService;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** First-run data: an optional real admin, and fictional sample accounts for demonstrations. */
@Component
public class DataSeeder implements ApplicationRunner {
    private static final String DEMO_PASSWORD = "oota1234";

    private final UserRepository users;
    private final AdminRepository admins;
    private final DonationRepository donations;
    private final FoodRequestRepository requests;
    private final NotificationRepository alerts;
    private final LoginAttempts attempts;
    private final NotificationService notifications;
    private final PasswordEncoder encoder;
    private final boolean demo;
    private final String adminEmail;
    private final String adminPassword;

    public DataSeeder(UserRepository users, AdminRepository admins, DonationRepository donations,
                      FoodRequestRepository requests, NotificationRepository alerts, LoginAttempts attempts,
                      NotificationService notifications, PasswordEncoder encoder,
                      @Value("${oota.demo-data}") boolean demo, @Value("${oota.admin.email}") String adminEmail,
                      @Value("${oota.admin.password}") String adminPassword) {
        this.users = users;
        this.admins = admins;
        this.donations = donations;
        this.requests = requests;
        this.alerts = alerts;
        this.attempts = attempts;
        this.notifications = notifications;
        this.encoder = encoder;
        this.demo = demo;
        this.adminEmail = adminEmail;
        this.adminPassword = adminPassword;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) { seed(); }

    /** Deletes everything and starts again as on first run. Refused unless sample data is on, to protect real data. */
    @Transactional
    public void reset() {
        if (!demo) throw BusinessException.forbidden("Reset is only available when sample data is turned on.");
        // Children first, because of the foreign keys.
        alerts.deleteAllInBatch();
        requests.deleteAllInBatch();
        donations.deleteAllInBatch();
        users.deleteAllInBatch();
        attempts.clear();
        seed();
    }

    private void seed() {
        boolean empty = users.count() == 0;
        if (!adminEmail.isBlank() && !adminPassword.isBlank() && admins.count() == 0) {
            users.save(new Admin("Administrator", adminEmail, encoder.encode(adminPassword), "0000000000"));
        }
        if (demo && empty) seedDemo(encoder.encode(DEMO_PASSWORD));
    }

    private void seedDemo(String hash) {
        if (admins.count() == 0) users.save(new Admin("Oota Admin", "admin@oota.demo", hash, "9000000001"));

        Restaurant restaurant = new Restaurant("Malligé Tiffin Room", "restaurant@oota.demo", hash, "9000000002", "10000000000001");
        Hotel hotel = new Hotel("Hotel Kaveri Residency", "hotel@oota.demo", hash, "9000000003", "10000000000002");
        IndividualDonor person = new IndividualDonor("Ananya Rao", "donor@oota.demo", hash, "9000000004");
        Ngo ngo = new Ngo("Akshara Shelter Trust", "ngo@oota.demo", hash, "9000000005", "KA/2019/0231445", 120);
        IndividualRecipient family = new IndividualRecipient("Ramesh Kumar", "family@oota.demo", hash, "9000000006", 5);
        Ngo waitingNgo = new Ngo("Hasiru Community Kitchen", "newngo@oota.demo", hash, "9000000007", "KA/2024/0388120", 60);
        Restaurant waitingCafe = new Restaurant("Third Cross Café", "newcafe@oota.demo", hash, "9000000008", "10000000000003");

        place(restaurant, "14, 80 Feet Road", "Rajarajeshwari Nagar");
        place(hotel, "2, Mysore Road", "Kengeri");
        place(person, "Flat 304, Lake View Apartments", "Jayanagar");
        place(ngo, "7, Temple Street", "Rajarajeshwari Nagar");
        place(family, "22, 5th Main", "Kengeri");
        place(waitingNgo, "9, Market Road", "Yeshwanthpur");
        place(waitingCafe, "31, 3rd Cross", "Malleshwaram");
        for (Verifiable organisation : List.of(restaurant, hotel, ngo)) organisation.setVerified(true);
        users.saveAll(List.of(restaurant, hotel, person, ngo, family, waitingNgo, waitingCafe));

        // Open listings
        Donation bisibele = list(new CookedMeal(restaurant, "Bisi bele bath and curd rice", Diet.VEG, 60,
                ago(1), in(2.5)), "Packed in steel containers. Please bring your own vessels.", "Milk, cashew");
        list(new CookedMeal(hotel, "Wedding lunch: pulao, dal and salad", Diet.VEG, 140, ago(3), in(18),
                Storage.REFRIGERATED), "Chilled within an hour of service. Loading bay at the rear gate.", "Milk");
        list(new CookedMeal(hotel, "Egg curry with chapati", Diet.EGG, 35, ago(3.2), in(0.75)),
                "Ready to collect now.", "Egg, wheat");
        list(new FreshProduce(person, "Bananas and guavas", Diet.VEGAN, 25, ago(20), in(40)),
                "From our apartment garden.", null);
        list(new PackagedFood(restaurant, "Sealed rusk and biscuit packs", Diet.VEG, 80, in(24 * 12), in(24 * 60)),
                "Two cartons, unopened.", "Wheat, milk");
        list(new PackagedFood(person, "Rice and toor dal, 1 kg packs", Diet.VEGAN, 40, in(24 * 20), in(24 * 150)),
                "Ten packs of each.", null);

        FoodRequest waiting = requests.save(new FoodRequest(bisibele, family, 8, "We can come within the hour."));
        notifications.send(restaurant, family.getName() + " asked for " + waiting.getServings() + " servings of "
                + bisibele.getTitle() + ".", bisibele);

        // Completed pickups over the last two weeks, so the charts have something to show
        history(restaurant, ngo, "Lemon rice", 45, 13, 5);
        history(hotel, ngo, "Vegetable biryani", 90, 11, 5);
        history(person, family, "Homemade chapati and palya", 10, 10, 4);
        history(restaurant, ngo, "Idli and sambar", 60, 8, 4);
        history(hotel, ngo, "Conference lunch boxes", 110, 6, 5);
        history(restaurant, family, "Puliyogare", 8, 5, 5);
        history(hotel, ngo, "Jeera rice and dal", 75, 3, null);
        history(restaurant, ngo, "Upma and kesari bath", 50, 1, 5);
    }

    private static void place(User user, String address, String area) {
        user.updateContact(user.getName(), user.getPhone(), address, area, "Bengaluru");
    }

    private Donation list(Donation donation, String description, String allergens) {
        donation.setDetails(description, allergens);
        return donations.save(donation);
    }

    private void history(Donor donor, Recipient recipient, String title, int servings, int daysAgo, Integer rating) {
        Instant pickup = ago(24 * daysAgo);
        Donation donation = donations.save(new CookedMeal(donor, title, Diet.VEG, servings,
                pickup.minus(Duration.ofHours(2)), pickup.plus(Duration.ofHours(1))));
        FoodRequest request = new FoodRequest(donation, recipient, servings);
        request.accept("000000");
        request.collect("000000", pickup);
        if (rating != null) request.rate(rating, null);
        requests.save(request);
    }

    private static Instant ago(double hours) { return in(-hours); }

    private static Instant in(double hours) { return Instant.now().plusSeconds(Math.round(hours * 3600)); }
}
