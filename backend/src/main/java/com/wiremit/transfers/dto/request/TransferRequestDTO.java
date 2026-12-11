package com.wiremit.transfers.dto.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.UUID;

public record TransferRequestDTO(

        @NotNull(message = "Customer ID is required")
        UUID customerId,

        @NotNull(message = "Recipient ID is required")
        UUID recipientId,

        @NotNull(message = "Transfer amount is required")
        @DecimalMin(value = "10.00", message = "Minimum transfer amount is 10.00")
        @DecimalMax(value = "1000.00", message = "Maximum transfer amount is 1000.00")
        BigDecimal amount

) {
}
