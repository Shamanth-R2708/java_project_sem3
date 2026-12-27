package com.oota.repository;

import com.oota.model.Recipient;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RecipientRepository extends JpaRepository<Recipient, Long> {
    List<Recipient> findByCityIgnoreCaseAndActiveTrue(String city);
}
