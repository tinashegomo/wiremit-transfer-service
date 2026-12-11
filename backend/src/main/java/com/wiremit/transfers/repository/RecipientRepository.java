package com.wiremit.transfers.repository;

import com.wiremit.transfers.entity.Recipient;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RecipientRepository extends JpaRepository<Recipient, UUID> {

    Optional<Recipient> findByRecipientIdAndCustomer_CustomerId(UUID recipientId, UUID customerId);
    List<Recipient> findByCustomer_CustomerId(UUID customerId);
}
