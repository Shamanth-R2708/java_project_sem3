package com.oota.repository;

import com.oota.model.Donation;
import com.oota.model.DonationStatus;
import com.oota.model.Donor;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DonationRepository extends JpaRepository<Donation, Long> {
    @EntityGraph(attributePaths = "donor")
    List<Donation> findByStatusAndPickupByAfter(DonationStatus status, Instant now);

    List<Donation> findByStatusInAndPickupByLessThanEqual(Collection<DonationStatus> statuses, Instant now);

    @EntityGraph(attributePaths = "donor")
    List<Donation> findByDonorOrderByCreatedAtDescIdDesc(Donor donor);

    @EntityGraph(attributePaths = "donor")
    List<Donation> findAllByOrderByCreatedAtDescIdDesc();
}
