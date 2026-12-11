package com.wiremit.transfers.dto.response;

import java.time.LocalDateTime;
import java.util.UUID;

public record RecipientResponseDTO(
        UUID recipientId,
        UUID customerId,
        String firstName,
        String lastName,
        String email,
        String phoneNumber,
        LocalDateTime createdAt
) {
}
