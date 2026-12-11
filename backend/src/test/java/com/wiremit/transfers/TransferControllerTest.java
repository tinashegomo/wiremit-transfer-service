
package com.wiremit.transfers.controller;

import com.wiremit.transfers.dto.request.TransferRequestDTO;
import com.wiremit.transfers.dto.response.TransferResponseDTO;
import com.wiremit.transfers.enums.TransferStatus;
import com.wiremit.transfers.exception.GlobalExceptionHandler;
import com.wiremit.transfers.exception.ResourceNotFoundException;
import com.wiremit.transfers.exception.TransferCancellationException;
import com.wiremit.transfers.service.TransferService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TransferController.class)
@Import(GlobalExceptionHandler.class)
class TransferControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TransferService transferService;

    private final UUID customerId =
            UUID.fromString("11111111-1111-1111-1111-111111111111");

    private final UUID recipientId =
            UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa");

    private final UUID transferId =
            UUID.fromString("10000000-0000-0000-0000-000000000001");

    private TransferResponseDTO createResponse(TransferStatus status) {

        return new TransferResponseDTO(
                transferId,
                customerId,
                recipientId,
                new BigDecimal("100.00"),
                new BigDecimal("3.00"),
                new BigDecimal("103.00"),
                status,
                LocalDateTime.now()
        );
    }

    // TEST 1: Successfully create a transfer

    @Test
    void shouldCreateTransferSuccessfully() throws Exception {

        when(transferService.createTransfer(any(TransferRequestDTO.class)))
                .thenReturn(createResponse(TransferStatus.PENDING));

        mockMvc.perform(post("/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "customerId": "11111111-1111-1111-1111-111111111111",
                                    "recipientId": "aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa",
                                    "amount": 100.00
                                }
                                """))

                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.transferId").value(transferId.toString()))
                .andExpect(jsonPath("$.amount").value(100.00))
                .andExpect(jsonPath("$.fee").value(3.00))
                .andExpect(jsonPath("$.total").value(103.00))
                .andExpect(jsonPath("$.status").value("PENDING"));

        verify(transferService, times(1))
                .createTransfer(any(TransferRequestDTO.class));
    }

    // TEST 2: Reject an invalid transfer amount

    @Test
    void shouldRejectTransferWhenAmountIsBelowMinimum() throws Exception {

        mockMvc.perform(post("/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "customerId": "11111111-1111-1111-1111-111111111111",
                                    "recipientId": "aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa",
                                    "amount": 5.00
                                }
                                """))

                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").exists());

        verifyNoInteractions(transferService);
    }

    // TEST 3: Successfully retrieve an existing transfer

    @Test
    void shouldGetTransferSuccessfully() throws Exception {

        when(transferService.getTransferById(transferId))
                .thenReturn(createResponse(TransferStatus.PENDING));

        mockMvc.perform(get("/transfers/{transferId}", transferId))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$.transferId").value(transferId.toString()))
                .andExpect(jsonPath("$.amount").value(100.00))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    // TEST 4: Return 404 when transfer does not exist

    @Test
    void shouldReturn404WhenTransferDoesNotExist() throws Exception {

        when(transferService.getTransferById(transferId))
                .thenThrow(new ResourceNotFoundException("Transfer not found"));

        mockMvc.perform(get("/transfers/{transferId}", transferId))

                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Transfer not found"));
    }

    // TEST 5: Successfully cancel a pending transfer

    @Test
    void shouldCancelPendingTransferSuccessfully() throws Exception {

        when(transferService.cancelTransfer(transferId))
                .thenReturn(createResponse(TransferStatus.CANCELLED));

        mockMvc.perform(patch("/transfers/{transferId}/cancel", transferId))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));

        verify(transferService, times(1))
                .cancelTransfer(transferId);
    }

    // TEST 6: Reject cancellation of a non-pending transfer

    @Test
    void shouldReturn409WhenCancellingNonPendingTransfer() throws Exception {

        when(transferService.cancelTransfer(transferId))
                .thenThrow(new TransferCancellationException(
                        "Only pending transfers can be cancelled"
                ));

        mockMvc.perform(patch("/transfers/{transferId}/cancel", transferId))

                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message")
                        .value("Only pending transfers can be cancelled"));
    }
}
