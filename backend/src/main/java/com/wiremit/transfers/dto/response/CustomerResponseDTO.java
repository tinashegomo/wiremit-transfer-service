package com.wiremit.transfers.dto.response;

import java.time.LocalDateTime;
import java.util.UUID;

public record CustomerResponseDTO(

        UUID customerId,
        String firstName,
        String lastName,
        String email,
        LocalDateTime createdAt

) {}
