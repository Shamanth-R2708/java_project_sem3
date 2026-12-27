package com.oota.service;

import com.oota.dto.Views.*;
import com.oota.model.*;
import com.oota.repository.*;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class StatsService {
    private static final int CHART_DAYS = 14;

    private final FoodRequestRepository requests;
    private final DonationRepository donations;
    private final UserRepository users;
    private final ZoneId zone;
    private final boolean demo;

    public StatsService(FoodRequestRepository requests, DonationRepository donations, UserRepository users,
                        @Value("${oota.zone}") String zone, @Value("${oota.demo-data}") boolean demo) {
        this.requests = requests;
        this.donations = donations;
        this.users = users;
        this.zone = ZoneId.of(zone);
        this.demo = demo;
    }

    /** METHOD OVERLOADING: impact of the whole platform, of a donor or recipient, or of a given set of requests. */
    public Impact impact() { return impact(requests.findByStatus(RequestStatus.COLLECTED)); }

    public Impact impact(Donor donor) {
        return ofCollected(requests.findByDonationDonorOrderByCreatedAtDescIdDesc(donor));
    }

    public Impact impact(Recipient recipient) {
        return ofCollected(requests.findByRecipientOrderByCreatedAtDescIdDesc(recipient));
    }

    private Impact ofCollected(List<FoodRequest> all) {
        return impact(all.stream().filter(r -> r.getStatus() == RequestStatus.COLLECTED).toList());
    }

    private Impact impact(List<FoodRequest> collected) {
        Map<LocalDate, Integer> byDay = collected.stream().collect(Collectors.groupingBy(
                r -> r.getCollectedAt().atZone(zone).toLocalDate(),
                Collectors.summingInt(FoodRequest::getServings)));
        LocalDate today = LocalDate.now(zone);
        List<Day> daily = new ArrayList<>();
        for (int i = CHART_DAYS - 1; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            daily.add(new Day(date, byDay.getOrDefault(date, 0)));
        }
        int servings = ImpactCalculator.servings(collected);
        return new Impact(servings, collected.size(), ImpactCalculator.foodKg(collected),
                ImpactCalculator.co2Kg(servings), daily);
    }

    public PublicStats publicStats() {
        List<User> active = users.findAll().stream().filter(User::canTransact).toList();
        int available = open().stream().mapToInt(Donation::getAvailableServings).sum();
        return new PublicStats(impact(), count(active, Role.DONOR), count(active, Role.RECIPIENT), available, demo);
    }

    public AdminSummary adminSummary() {
        List<User> all = users.findAll();
        long waiting = all.stream()
                .filter(u -> u.isActive() && u instanceof Verifiable v && !v.isVerified()).count();
        return new AdminSummary(impact(), count(all, Role.DONOR), count(all, Role.RECIPIENT), open().size(), waiting);
    }

    private List<Donation> open() {
        return donations.findByStatusAndPickupByAfter(DonationStatus.AVAILABLE, Instant.now());
    }

    private static long count(List<User> users, Role role) {
        return users.stream().filter(u -> u.getRole() == role).count();
    }
}
