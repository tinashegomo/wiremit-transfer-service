package com.wiremit.transfers.repository;

import com.wiremit.transfers.entity.Transfer;
import com.wiremit.transfers.enums.TransferStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface TransferRepository extends JpaRepository<Transfer, UUID> {

    List<Transfer> findByCustomer_CustomerIdOrderByCreatedAtDesc(
            UUID customerId
    );

    List<Transfer> findByCustomer_CustomerIdAndStatusOrderByCreatedAtDesc(
            UUID customerId,
            TransferStatus status
    );

}
