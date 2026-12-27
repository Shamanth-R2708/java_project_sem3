package com.oota.service;

import com.oota.dto.Inputs.*;
import com.oota.dto.Views.RequestView;
import com.oota.model.*;
import com.oota.repository.*;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class RequestService {
    private static final int MAX_OPEN_REQUESTS = 5;
    private static final Set<RequestStatus> OPEN = Set.of(RequestStatus.PENDING, RequestStatus.ACCEPTED);

    private final FoodRequestRepository requests;
    private final DonationRepository donations;
    private final AccountService accounts;
    private final NotificationService notifications;
    private final SecureRandom random = new SecureRandom();

    public RequestService(FoodRequestRepository requests, DonationRepository donations,
                          AccountService accounts, NotificationService notifications) {
        this.requests = requests;
        this.donations = donations;
        this.accounts = accounts;
        this.notifications = notifications;
    }

    public RequestView create(String email, Long donationId, NewRequest in) {
        Recipient recipient = accounts.cleared(email, Recipient.class);
        Donation donation = donations.findById(donationId)
                .orElseThrow(() -> BusinessException.notFound("This listing"));
        if (!donation.isOpenAt(Instant.now())) throw new BusinessException("This listing is no longer available.");
        if (in.servings() > donation.getAvailableServings()) {
            throw new BusinessException("Only " + donation.getAvailableServings() + " servings are left.");
        }
        if (in.servings() > recipient.getMaxServingsPerRequest()) {
            throw new BusinessException("Your account can request up to " + recipient.getMaxServingsPerRequest()
                    + " servings at a time.");
        }
        List<FoodRequest> open = requests.findByRecipientAndStatusIn(recipient, OPEN);
        if (open.stream().anyMatch(r -> r.getDonation().getId().equals(donationId))) {
            throw new BusinessException("You already have an open request for this listing.");
        }
        if (open.size() >= MAX_OPEN_REQUESTS) {
            throw new BusinessException("You have " + MAX_OPEN_REQUESTS
                    + " open requests. Collect or cancel one before asking for more.");
        }
        FoodRequest request = requests.save(new FoodRequest(donation, recipient, in.servings(), in.message()));
        notifications.send(donation.getDonor(), recipient.getName() + " asked for " + in.servings()
                + " servings of " + donation.getTitle() + ".", donation);
        return RequestView.forRecipient(request);
    }

    @Transactional(readOnly = true)
    public List<RequestView> listForRecipient(String email) {
        return requests.findByRecipientOrderByCreatedAtDescIdDesc(accounts.current(email, Recipient.class)).stream()
                .map(RequestView::forRecipient).toList();
    }

    @Transactional(readOnly = true)
    public List<RequestView> listForDonor(String email) {
        return requests.findByDonationDonorOrderByCreatedAtDescIdDesc(accounts.current(email, Donor.class)).stream()
                .map(RequestView::forDonor).toList();
    }

    public RequestView accept(String email, Long id) {
        FoodRequest request = forDonor(accounts.cleared(email, Donor.class), id);
        if (!Instant.now().isBefore(request.getDonation().getPickupBy())) {
            throw new BusinessException("The pickup deadline has passed.");
        }
        request.accept(String.format("%06d", random.nextInt(1_000_000)));
        notifications.send(request.getRecipient(), request.getDonation().getDonor().getName() + " accepted your request for "
                + request.getDonation().getTitle() + ". Your pickup code is ready.", request.getDonation());
        return RequestView.forDonor(request);
    }

    public RequestView decline(String email, Long id) {
        FoodRequest request = forDonor(accounts.current(email, Donor.class), id);
        request.decline();
        notifications.send(request.getRecipient(), "Your request for " + request.getDonation().getTitle()
                + " was declined.", request.getDonation());
        return RequestView.forDonor(request);
    }

    public RequestView collect(String email, Long id, Collect in) {
        FoodRequest request = forDonor(accounts.current(email, Donor.class), id);
        if (!Instant.now().isBefore(request.getDonation().getPickupBy())) {
            throw new BusinessException("The pickup deadline has passed.");
        }
        request.collect(in.code().trim(), Instant.now());
        notifications.send(request.getRecipient(), "You collected " + request.getServings() + " servings of "
                + request.getDonation().getTitle() + ". How was it?", request.getDonation());
        return RequestView.forDonor(request);
    }

    public RequestView cancel(String email, Long id) {
        FoodRequest request = forRecipient(email, id);
        request.closeAs(RequestStatus.CANCELLED);
        notifications.send(request.getDonation().getDonor(), request.getRecipient().getName()
                + " cancelled their request for " + request.getDonation().getTitle() + ".", request.getDonation());
        return RequestView.forRecipient(request);
    }

    public RequestView rate(String email, Long id, Rating in) {
        FoodRequest request = forRecipient(email, id);
        request.rate(in.rating(), in.feedback());
        notifications.send(request.getDonation().getDonor(), request.getRecipient().getName() + " rated "
                + request.getDonation().getTitle() + " " + in.rating() + " out of 5.", request.getDonation());
        return RequestView.forRecipient(request);
    }

    /** Other people's requests are reported as missing, so ids can't be probed. */
    private FoodRequest forDonor(Donor donor, Long id) {
        return requests.findById(id).filter(r -> r.getDonation().getDonor().getId().equals(donor.getId()))
                .orElseThrow(() -> BusinessException.notFound("This request"));
    }

    private FoodRequest forRecipient(String email, Long id) {
        Recipient recipient = accounts.current(email, Recipient.class);
        return requests.findById(id).filter(r -> r.getRecipient().getId().equals(recipient.getId()))
                .orElseThrow(() -> BusinessException.notFound("This request"));
    }
}
