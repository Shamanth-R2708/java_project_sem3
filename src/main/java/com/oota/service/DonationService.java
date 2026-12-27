package com.oota.service;

import com.oota.dto.Inputs.NewDonation;
import com.oota.dto.Views.DonationView;
import com.oota.matching.MatchingStrategy;
import com.oota.model.*;
import com.oota.repository.*;
import java.time.Instant;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class DonationService {
    private static final Set<RequestStatus> OPEN = Set.of(RequestStatus.PENDING, RequestStatus.ACCEPTED);

    private final DonationRepository donations;
    private final FoodRequestRepository requests;
    private final RecipientRepository recipients;
    private final AccountService accounts;
    private final NotificationService notifications;
    private final Map<String, MatchingStrategy> strategies;

    public DonationService(DonationRepository donations, FoodRequestRepository requests,
                           RecipientRepository recipients, AccountService accounts,
                           NotificationService notifications, List<MatchingStrategy> strategies) {
        this.donations = donations;
        this.requests = requests;
        this.recipients = recipients;
        this.accounts = accounts;
        this.notifications = notifications;
        this.strategies = strategies.stream()
                .collect(Collectors.toMap(MatchingStrategy::getKey, Function.identity()));
    }

    public DonationView create(String email, NewDonation in) {
        Donor donor = accounts.cleared(email, Donor.class);
        Donation donation = donations.save(DonationFactory.create(donor, in, Instant.now()));
        List<Recipient> nearby = recipients.findByCityIgnoreCaseAndActiveTrue(donation.getCity()).stream()
                .filter(User::canTransact).toList();
        notifications.send(nearby, donor.getName() + " listed " + donation.getTotalServings() + " servings of "
                + donation.getTitle() + " in " + donation.getArea() + ".", donation);
        return DonationView.of(donation, true, null);
    }

    @Transactional(readOnly = true)
    public List<DonationView> listOwn(String email) {
        Donor donor = accounts.current(email, Donor.class);
        return donations.findByDonorOrderByCreatedAtDescIdDesc(donor).stream()
                .map(d -> DonationView.of(d, true, null)).toList();
    }

    @Transactional(readOnly = true)
    public List<DonationView> listAll() {
        return donations.findAllByOrderByCreatedAtDescIdDesc().stream().map(DonationView::of).toList();
    }

    /** Open listings for visitors who are not signed in. */
    @Transactional(readOnly = true)
    public List<DonationView> preview() {
        return donations.findByStatusAndPickupByAfter(DonationStatus.AVAILABLE, Instant.now()).stream()
                .sorted(Comparator.comparing(Donation::getPickupBy)).limit(6).map(DonationView::anonymous).toList();
    }

    @Transactional(readOnly = true)
    public List<DonationView> browse(String email, String search, String city, FoodType type, Diet diet, String sort) {
        Recipient recipient = accounts.current(email, Recipient.class);
        Instant now = Instant.now();
        String text = search == null ? "" : search.trim().toLowerCase(Locale.ROOT);
        MatchingStrategy strategy = strategies.getOrDefault(sort, strategies.get("best"));
        return donations.findByStatusAndPickupByAfter(DonationStatus.AVAILABLE, now).stream()
                .filter(d -> type == null || d.getFoodType() == type)
                .filter(d -> diet == null || suits(d.getDiet(), diet))
                .filter(d -> city == null || city.isBlank() || d.getCity().equalsIgnoreCase(city.trim()))
                .filter(d -> text.isEmpty() || (d.getTitle() + " " + d.getArea() + " " + d.getDonor().getName())
                        .toLowerCase(Locale.ROOT).contains(text))
                .sorted(Comparator.comparingDouble((Donation d) -> strategy.score(d, recipient, now)).reversed()
                        .thenComparing(Donation::getPickupBy))
                .map(DonationView::of).toList();
    }

    /** Vegan food also suits people looking for vegetarian food. */
    private static boolean suits(Diet food, Diet wanted) {
        return food == wanted || (wanted == Diet.VEG && food == Diet.VEGAN);
    }

    @Transactional(readOnly = true)
    public DonationView get(String email, Long id) {
        User user = accounts.current(email);
        Donation donation = find(id);
        boolean owner = donation.getDonor().getId().equals(user.getId());
        if (user instanceof Donor && !owner) throw BusinessException.notFound("This listing");
        boolean collecting = user instanceof Recipient recipient
                && requests.findByDonationAndRecipientOrderByIdDesc(donation, recipient).stream()
                        .anyMatch(r -> r.getStatus() == RequestStatus.ACCEPTED);
        return DonationView.of(donation, owner || collecting, requests.averageRating(donation.getDonor()));
    }

    public void cancelOwn(String email, Long id) {
        Donor donor = accounts.current(email, Donor.class);
        Donation donation = find(id);
        if (!donation.getDonor().getId().equals(donor.getId())) throw BusinessException.notFound("This listing");
        cancel(donation, donor.getName() + " withdrew " + donation.getTitle() + ".");
    }

    public void cancelByAdmin(Long id) {
        Donation donation = find(id);
        cancel(donation, "An admin removed the listing " + donation.getTitle() + ".");
        notifications.send(donation.getDonor(), "An admin removed your listing " + donation.getTitle() + ".", donation);
    }

    /** Closes everything a user has open. Used when their account is suspended. */
    public void closeAllFor(User user) {
        if (user instanceof Donor donor) {
            for (Donation donation : donations.findByDonorOrderByCreatedAtDescIdDesc(donor)) {
                if (!donation.isClosed()) cancel(donation, donation.getTitle() + " is no longer available.");
            }
        } else if (user instanceof Recipient recipient) {
            for (FoodRequest request : requests.findByRecipientAndStatusIn(recipient, OPEN)) {
                request.closeAs(RequestStatus.CANCELLED);
                notifications.send(request.getDonation().getDonor(), "A request for "
                        + request.getDonation().getTitle() + " was cancelled.", request.getDonation());
            }
        }
    }

    private void cancel(Donation donation, String message) {
        if (donation.isClosed()) throw new BusinessException("This listing is already closed.");
        closeRequests(donation, RequestStatus.CANCELLED, message);
        // Food already handed over still counts, so a part-collected listing is completed, not cancelled.
        if (donation.getCollectedServings() > 0) donation.close();
        else donation.cancel();
    }

    /** Closes every listing whose pickup deadline has passed. Returns how many were closed. */
    public int expireOverdue(Instant now) {
        List<Donation> overdue = donations.findByStatusInAndPickupByLessThanEqual(
                Set.of(DonationStatus.AVAILABLE, DonationStatus.FULLY_RESERVED), now);
        for (Donation donation : overdue) {
            closeRequests(donation, RequestStatus.EXPIRED,
                    "The pickup deadline for " + donation.getTitle() + " has passed.");
            donation.close();
            notifications.send(donation.getDonor(), "Your listing " + donation.getTitle() + " reached its deadline. "
                    + donation.getCollectedServings() + " of " + donation.getTotalServings()
                    + " servings were collected.", donation);
        }
        return overdue.size();
    }

    private void closeRequests(Donation donation, RequestStatus status, String message) {
        for (FoodRequest request : requests.findByDonationAndStatusIn(donation, OPEN)) {
            request.closeAs(status);
            notifications.send(request.getRecipient(), message, donation);
        }
    }

    private Donation find(Long id) {
        return donations.findById(id).orElseThrow(() -> BusinessException.notFound("This listing"));
    }
}
