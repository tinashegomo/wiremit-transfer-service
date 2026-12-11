package com.wiremit.transfers.dto.response;

import com.wiremit.transfers.enums.TransferStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record TransferResponseDTO(

        UUID transferId,
        UUID customerId,
        UUID recipientId,
        BigDecimal amount,
        BigDecimal fee,
        BigDecimal total,
        TransferStatus status,
        LocalDateTime createdAt

) {
}
