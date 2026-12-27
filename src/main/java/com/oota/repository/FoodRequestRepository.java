package com.oota.repository;

import com.oota.model.Donation;
import com.oota.model.Donor;
import com.oota.model.FoodRequest;
import com.oota.model.Recipient;
import com.oota.model.RequestStatus;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface FoodRequestRepository extends JpaRepository<FoodRequest, Long> {
    @EntityGraph(attributePaths = {"donation", "donation.donor", "recipient"})
    List<FoodRequest> findByRecipientOrderByCreatedAtDescIdDesc(Recipient recipient);

    @EntityGraph(attributePaths = {"donation", "donation.donor", "recipient"})
    List<FoodRequest> findByDonationDonorOrderByCreatedAtDescIdDesc(Donor donor);

    List<FoodRequest> findByDonationAndStatusIn(Donation donation, Collection<RequestStatus> statuses);

    List<FoodRequest> findByRecipientAndStatusIn(Recipient recipient, Collection<RequestStatus> statuses);

    List<FoodRequest> findByDonationAndRecipientOrderByIdDesc(Donation donation, Recipient recipient);

    List<FoodRequest> findByStatus(RequestStatus status);

    @Query("select avg(r.rating) from FoodRequest r where r.donation.donor = ?1")
    Double averageRating(Donor donor);
}
