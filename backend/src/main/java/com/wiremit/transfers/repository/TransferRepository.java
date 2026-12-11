package com.wiremit.transfers.repository;

import com.wiremit.transfers.entity.Transfer;
import com.wiremit.transfers.enums.TransferStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface TransferRepository extends JpaRepository<Transfer, UUID> {
    List<Transfer> findByCustomerIdOrderByCreatedAtDesc(UUID customerId);

    List<Transfer> findByCustomerIdAndStatusOrderByCreatedAtDesc(UUID customerId, TransferStatus status);
}
